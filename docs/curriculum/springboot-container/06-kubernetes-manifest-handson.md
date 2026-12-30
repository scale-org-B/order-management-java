# 06 Kubernetes用YAMLを作成してデプロイする

[前へ：Docker Hubへのpush](./05-dockerhub-push.md) ｜ [次へ：Kubernetes CI/CDデプロイ課題](./07-kubernetes-cicd-assignment.md)

## この章について

この章では、第5章でDocker HubへpushしたSpring BootアプリとMariaDBをKubernetesへデプロイするため、9個のYAMLファイルを作成します。

Kubernetesの各リソースの仕組みやYAMLの基本構文は学習済みであることを前提とし、この章では説明しません。掲載された完成版を基に、AWS上に構築済みのworkstationでYAMLを作成し、手動デプロイと動作確認を行います。

YAMLはworkstation上の作業フォルダへ作成し、そこから`kubectl`でクラスタへ直接デプロイします。既存のリポジトリやGit操作は使用しません。第7章では、この章で確認したYAMLを基にCI/CDへつなげます。

## 前提条件

- 第5章までの演習が完了している
- Docker HubのPublicリポジトリに`attendance-management:1.0.0`が存在する
- AWS上に構築済みのworkstationへ接続できる
- workstationから対象のKubernetesクラスタを`kubectl`で操作できる
- ingress-nginxがインストール済みである
- IngressClass `nginx`を使用できる
- ロードバランサーからingress-nginxへHTTP通信が転送され、AWSマネジメントコンソールからロードバランサーのパブリックIPアドレスを確認できる
- local-path-provisionerがインストール済みである
- StorageClass `local-path`を使用できる

> local-path-provisionerは、この章を始める前にインストールされている必要があります。`local-path`が存在しない場合は作業を開始せず、講師またはクラスタ管理者へ確認してください。インストール方法の基準は、[Rancher公式のlocal-path-provisioner](https://github.com/rancher/local-path-provisioner)を参照してください。

この教材は、受講者ごとに独立したKubernetes環境とロードバランサーを使用する前提です。同じロードバランサーとingress-nginxを共有する場合、ホスト名なしの`/`はほかのIngressと競合するため、このYAMLをそのまま適用せず講師へ確認してください。

## 作業場所

すべてのコマンドは、AWS上のworkstationへSSH接続した後、そのworkstationのBashで実行します。

workstationのホームディレクトリに、この演習専用の作業フォルダを作成して移動します。

```bash
mkdir -p ~/attendance-management-k8s
cd ~/attendance-management-k8s
pwd
find . -maxdepth 1 -type f -print | sort
```

`pwd`で、ホームディレクトリ配下の`attendance-management-k8s`が表示されることを確認します。ファイルが表示された場合は以前の作業内容を確認し、内容を確認せずに上書きしないでください。

## 作成するファイル

```text
~/attendance-management-k8s
├── 00-namespace.yaml
├── 01-configmap.yaml
├── 02-secret.yaml
├── 03-mariadb-service.yaml
├── 04-mariadb-pvc.yaml
├── 05-mariadb-statefulset.yaml
├── 06-app-service.yaml
├── 07-app-deployment.yaml
└── 08-ingress.yaml
```

`02-secret.yaml`にはパスワードを平文で記入します。このファイルはGitへ登録せず、Secretの作成結果とキーを確認した後、workstationから削除します。

受講者が変更する値は次のとおりです。

| ファイル | 変更する値 |
| --- | --- |
| `02-secret.yaml` | `CHANGE_ME_...`を研修専用のパスワードへ変更する |
| `07-app-deployment.yaml` | `YOUR_DOCKERHUB_USERNAME`を自分のDocker Hubユーザー名へ変更する |

Namespaceは`attendance`、StorageClassは`local-path`、IngressClassは`nginx`を使用します。

Ingressにはホスト名を設定しません。ロードバランサーのパブリックIPアドレスへ直接アクセスします。

---

## 1. 事前確認

workstationからクラスタを確認します。

```bash
kubectl cluster-info
kubectl get nodes
kubectl get storageclass local-path
kubectl get ingressclass nginx
kubectl get pods -n local-path-storage
kubectl get pods -n ingress-nginx
```

次を確認してからYAMLを作成します。

- Worker Nodeが`Ready`である
- StorageClass `local-path`が存在する
- IngressClass `nginx`が存在する
- local-path-provisionerが`Running`である
- ingress-nginx Controllerが`Running`である
- AWSマネジメントコンソールからロードバランサーのパブリックIPアドレスを確認できる

Namespace名が異なる場合は、`kubectl get pods --all-namespaces`で対象Podを確認してください。

---

## 2. NamespaceのYAMLを作成する

作成ファイル：

```text
00-namespace.yaml
```

ファイル全体：

```yaml
# 勤怠管理アプリ一式を配置するNamespace
apiVersion: v1
kind: Namespace
metadata:
  name: attendance
  labels:
    # 第7章以降でも同じアプリ一式を識別できるようにする
    app.kubernetes.io/part-of: attendance-management
    environment: handson
```

---

## 3. ConfigMapのYAMLを作成する

作成ファイル：

```text
01-configmap.yaml
```

ファイル全体：

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: attendance-config
  namespace: attendance
  labels:
    app.kubernetes.io/part-of: attendance-management
data:
  # Spring Bootの起動設定
  APP_NAME: attendance-kubernetes
  LOG_LEVEL: INFO
  SPRING_PROFILES_ACTIVE: prod
  SERVER_PORT: "8080"
  SERVER_ADDRESS: "0.0.0.0"
  SESSION_COOKIE_NAME: ATTENDANCE_K8S_SESSION

  # MariaDBへの接続設定
  DB_URL: "jdbc:mariadb://mariadb:3306/attendance?useUnicode=true&characterEncoding=utf8"
  DB_USER: attendance_app
  DB_DRIVER: org.mariadb.jdbc.Driver
  SHOW_SQL: "false"

  # 研修用初期ユーザーを登録する
  APP_SEED_ENABLED: "true"

  # MariaDBの初期化設定
  MARIADB_DATABASE: attendance
  MARIADB_USER: attendance_app
```

---

## 4. SecretのYAMLを作成する

作成ファイル：

```text
02-secret.yaml
```

このYAMLでは`stringData`を使用します。値をbase64へ変換する必要はありません。Kubernetesへ作成すると`data`へ変換されますが、base64は暗号化ではありません。

実際の業務用パスワードを流用せず、この研修専用の値を使用してください。`MARIADB_PASSWORD`と`DB_PASSWORD`には、必ず同じパスワードを設定します。

> **重要：`CHANGE_ME_...`は、そのまま使用できるパスワードではありません。**
>
> 下のYAMLを保存した後、4種類すべてを自分の研修用パスワードへ変更してください。変更前に`kubectl create -f`や`kubectl apply -f`を実行すると、`CHANGE_ME_...`という文字列自体がパスワードとして登録されます。

ファイル全体：

```yaml
# 研修専用のパスワードを保持するSecret
apiVersion: v1
kind: Secret
metadata:
  name: attendance-secrets
  namespace: attendance
  labels:
    app.kubernetes.io/part-of: attendance-management
type: Opaque
stringData:
  # 重要：次のCHANGE_ME_...は、クラスタへ作成する前に必ず変更する
  # MariaDBユーザーとSpring BootのDB接続には同じパスワードを使用する
  MARIADB_PASSWORD: "CHANGE_ME_DB_PASSWORD"
  DB_PASSWORD: "CHANGE_ME_DB_PASSWORD"

  # MariaDBのrootユーザーで使用する
  MARIADB_ROOT_PASSWORD: "CHANGE_ME_ROOT_PASSWORD"

  # 研修用初期ユーザーで使用する
  APP_SEED_ADMIN_PASSWORD: "CHANGE_ME_ADMIN_PASSWORD"
  APP_SEED_USER_PASSWORD: "CHANGE_ME_USER_PASSWORD"
```

実際のパスワードを入力する前に、workstation上でこのファイルを自分だけが読み書きできる状態にします。

```bash
chmod 600 02-secret.yaml
```

権限を変更した後、4種類の`CHANGE_ME_...`を、講師が指定した条件を満たす研修専用のパスワードへ置き換えてください。`CHANGE_ME_DB_PASSWORD`は2か所とも同じ値へ置き換えます。

この教材ではYAMLの書き換えミスを避けるため、英大文字・英小文字・数字と`!`、`@`、`#`、`$`、`%`、`_`、`-`を組み合わせてください。ダブルクォート（`"`）、バックスラッシュ（`\`）、空白は使用しません。

設定する値とSecretのキーの対応は次のとおりです。

| YAML内の置き換え対象 | Secretのキー | 使用目的 |
| --- | --- | --- |
| `CHANGE_ME_DB_PASSWORD` | `MARIADB_PASSWORD`、`DB_PASSWORD` | MariaDBユーザーとSpring BootのDB接続で同じパスワードを使用する |
| `CHANGE_ME_ROOT_PASSWORD` | `MARIADB_ROOT_PASSWORD` | MariaDBのrootユーザーで使用する |
| `CHANGE_ME_ADMIN_PASSWORD` | `APP_SEED_ADMIN_PASSWORD` | 初期管理者`admin`で使用する |
| `CHANGE_ME_USER_PASSWORD` | `APP_SEED_USER_PASSWORD` | 初期一般ユーザー`user1`で使用する |

設定するパスワードは4種類ですが、DB用の同じ値を2つのキーへ設定するため、Secretには5個のキーが作成されます。

置き換え忘れを確認します。

```bash
grep -n "CHANGE_ME_" 02-secret.yaml
```

何も表示されないことを確認してください。確認のために`cat 02-secret.yaml`などでパスワードを画面へ表示しないでください。

> `02-secret.yaml`はworkstation内だけで使用します。Gitリポジトリへコピーしたり、commitやpushを行ったりしないでください。

---

## 5. MariaDB用ServiceのYAMLを作成する

作成ファイル：

```text
03-mariadb-service.yaml
```

ファイル全体：

```yaml
# Spring BootアプリとStatefulSetから共通名「mariadb」で参照する
apiVersion: v1
kind: Service
metadata:
  name: mariadb
  namespace: attendance
  labels:
    app.kubernetes.io/name: mariadb
    app.kubernetes.io/part-of: attendance-management
spec:
  # StatefulSetのserviceNameと合わせる
  clusterIP: None
  ports:
    - name: mysql
      port: 3306
      targetPort: mysql
      protocol: TCP
  selector:
    app.kubernetes.io/name: mariadb
    app.kubernetes.io/component: database
```

---

## 6. MariaDB用PVCのYAMLを作成する

作成ファイル：

```text
04-mariadb-pvc.yaml
```

ファイル全体：

```yaml
# MariaDBのデータをPodの作り直し後も保持する
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: mariadb-data
  namespace: attendance
  labels:
    app.kubernetes.io/name: mariadb
    app.kubernetes.io/part-of: attendance-management
spec:
  accessModes:
    - ReadWriteOnce
  # 事前インストール済みのlocal-path-provisionerを使用する
  storageClassName: local-path
  resources:
    requests:
      storage: 2Gi
```

> `local-path`はNode上のローカルディスクを使用します。この演習ではデータ保持を確認できますが、Node障害時の高可用性やバックアップを提供するものではありません。

---

## 7. MariaDB StatefulSetのYAMLを作成する

作成ファイル：

```text
05-mariadb-statefulset.yaml
```

ファイル全体：

```yaml
# MariaDBを1 Podで起動し、既存PVCへデータを保存する
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: mariadb
  namespace: attendance
  labels:
    app.kubernetes.io/name: mariadb
    app.kubernetes.io/part-of: attendance-management
spec:
  # 03-mariadb-service.yamlのService名と合わせる
  serviceName: mariadb
  # 1個のPVCを共有しないよう、この演習では1 Podに固定する
  replicas: 1
  selector:
    matchLabels:
      app.kubernetes.io/name: mariadb
      app.kubernetes.io/component: database
  template:
    metadata:
      labels:
        app.kubernetes.io/name: mariadb
        app.kubernetes.io/component: database
        app.kubernetes.io/part-of: attendance-management
    spec:
      terminationGracePeriodSeconds: 30
      containers:
        - name: mariadb
          # 演習中に意図しないバージョン変更が起きないよう固定する
          image: mariadb:11.4
          imagePullPolicy: IfNotPresent
          ports:
            - name: mysql
              containerPort: 3306
              protocol: TCP

          # DB名とユーザー名はConfigMap、パスワードはSecretから取得する
          env:
            - name: MARIADB_DATABASE
              valueFrom:
                configMapKeyRef:
                  name: attendance-config
                  key: MARIADB_DATABASE
            - name: MARIADB_USER
              valueFrom:
                configMapKeyRef:
                  name: attendance-config
                  key: MARIADB_USER
            - name: MARIADB_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: attendance-secrets
                  key: MARIADB_PASSWORD
            - name: MARIADB_ROOT_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: attendance-secrets
                  key: MARIADB_ROOT_PASSWORD

          # MariaDBが接続を受け付けられる状態になってからReadyにする
          readinessProbe:
            exec:
              command:
                - sh
                - -c
                - 'mariadb-admin ping -h 127.0.0.1 -uroot -p"${MARIADB_ROOT_PASSWORD}" --silent'
            initialDelaySeconds: 10
            periodSeconds: 5
            timeoutSeconds: 3
            failureThreshold: 12

          # MariaDBコンテナが使用するCPUとメモリの目安を設定する
          resources:
            requests:
              cpu: 100m
              memory: 256Mi
            limits:
              cpu: 500m
              memory: 768Mi

          # 04-mariadb-pvc.yamlのPVCをMariaDBのデータ領域へ割り当てる
          volumeMounts:
            - name: mariadb-data
              mountPath: /var/lib/mysql

      volumes:
        - name: mariadb-data
          persistentVolumeClaim:
            claimName: mariadb-data
```

---

## 8. Spring Bootアプリ用ServiceのYAMLを作成する

作成ファイル：

```text
06-app-service.yaml
```

ファイル全体：

```yaml
# IngressからSpring Bootアプリへ接続するためのService
apiVersion: v1
kind: Service
metadata:
  name: attendance-app
  namespace: attendance
  labels:
    app.kubernetes.io/name: attendance-app
    app.kubernetes.io/part-of: attendance-management
spec:
  # クラスタ内とIngressからのみ利用する
  type: ClusterIP
  ports:
    - name: http
      port: 80
      targetPort: http
      protocol: TCP
  selector:
    app.kubernetes.io/name: attendance-app
    app.kubernetes.io/component: application
```

---

## 9. Spring BootアプリのDeployment YAMLを作成する

作成ファイル：

```text
07-app-deployment.yaml
```

`YOUR_DOCKERHUB_USERNAME`を、自分のDocker Hubユーザー名へ置き換えてください。

ファイル全体：

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: attendance-app
  namespace: attendance
  labels:
    app.kubernetes.io/name: attendance-app
    app.kubernetes.io/part-of: attendance-management
spec:
  # ハンズオンではアプリを1 Podで起動する
  replicas: 1
  revisionHistoryLimit: 3
  progressDeadlineSeconds: 300
  selector:
    matchLabels:
      app.kubernetes.io/name: attendance-app
      app.kubernetes.io/component: application
  template:
    metadata:
      labels:
        app.kubernetes.io/name: attendance-app
        app.kubernetes.io/component: application
        app.kubernetes.io/part-of: attendance-management
    spec:
      # Dockerfileで設定した非rootユーザーと同じUIDで実行する
      securityContext:
        runAsNonRoot: true
        runAsUser: 10001
        seccompProfile:
          type: RuntimeDefault

      containers:
        - name: attendance-app
          # 自分のDocker Hubユーザー名へ変更する
          image: YOUR_DOCKERHUB_USERNAME/attendance-management:1.0.0
          imagePullPolicy: IfNotPresent
          ports:
            - name: http
              containerPort: 8080
              protocol: TCP

          # 秘密情報以外のアプリ設定をConfigMapからまとめて取得する
          envFrom:
            - configMapRef:
                name: attendance-config

          # パスワードはGit管理せず、クラスタ上のSecretから取得する
          env:
            - name: DB_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: attendance-secrets
                  key: DB_PASSWORD
            - name: APP_SEED_ADMIN_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: attendance-secrets
                  key: APP_SEED_ADMIN_PASSWORD
            - name: APP_SEED_USER_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: attendance-secrets
                  key: APP_SEED_USER_PASSWORD

          # ログイン画面が応答してからServiceの接続先へ追加する
          readinessProbe:
            httpGet:
              path: /login
              port: http
            initialDelaySeconds: 10
            periodSeconds: 5
            timeoutSeconds: 3
            failureThreshold: 12

          # Spring Bootコンテナが使用するCPUとメモリの目安を設定する
          resources:
            requests:
              cpu: 100m
              memory: 256Mi
            limits:
              cpu: 500m
              memory: 768Mi

          # コンテナからの権限昇格とルートファイルシステムへの書き込みを防ぐ
          securityContext:
            allowPrivilegeEscalation: false
            readOnlyRootFilesystem: true
            capabilities:
              drop:
                - ALL

          # Spring Bootが一時ファイルを書けるよう/tmpだけを用意する
          volumeMounts:
            - name: tmp
              mountPath: /tmp

      volumes:
        - name: tmp
          emptyDir:
            medium: Memory
            sizeLimit: 64Mi
```

この演習では、アプリが通信を受け付けられるかを`readinessProbe`で確認します。`livenessProbe`は、起動直後やDBの一時停止時に不要な再起動を繰り返さないよう省略しています。本番運用では、アプリの監視方針に合わせて専用のヘルスチェックを追加してください。

置き換え忘れを確認します。

```bash
grep -n "YOUR_DOCKERHUB_USERNAME" 07-app-deployment.yaml
```

何も表示されないことを確認してください。

---

## 10. IngressのYAMLを作成する

作成ファイル：

```text
08-ingress.yaml
```

ファイル全体：

```yaml
# ロードバランサーから受け取ったHTTPリクエストをSpring Bootアプリへ転送する
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: attendance
  namespace: attendance
  labels:
    app.kubernetes.io/name: attendance-app
    app.kubernetes.io/part-of: attendance-management
spec:
  # 事前導入済みのingress-nginxを使用する
  ingressClassName: nginx
  # hostを指定せず、ロードバランサーのパブリックIPアドレスへのリクエストを受け付ける
  rules:
    - http:
        paths:
          - path: /
            pathType: Prefix
            backend:
              service:
                name: attendance-app
                port:
                  number: 80
```

---

## 11. YAMLファイルを確認する

9個のファイルが作成されていることを確認します。

```bash
find . -maxdepth 1 -type f -name '*.yaml' -print | sort
```

表示されるファイル：

```text
./00-namespace.yaml
./01-configmap.yaml
./02-secret.yaml
./03-mariadb-service.yaml
./04-mariadb-pvc.yaml
./05-mariadb-statefulset.yaml
./06-app-service.yaml
./07-app-deployment.yaml
./08-ingress.yaml
```

置き換え忘れを確認します。

```bash
grep -R -n -E \
  "YOUR_DOCKERHUB_USERNAME|CHANGE_ME_" \
  .
```

何も表示されないことを確認してください。

client側のdry-runでYAMLを確認します。

```bash
kubectl apply --dry-run=client -f .
```

---

## 12. NamespaceとSecretを作成する

最初にNamespaceを作成します。

```bash
kubectl apply -f 00-namespace.yaml
kubectl get namespace attendance
```

### 12-1. 既存のSecretを確認する

`02-secret.yaml`をクラスタへ反映する前に、同じ名前のSecretがないことを確認します。

既存のSecretがないことを確認します。

```bash
kubectl get secret attendance-secrets \
  -n attendance \
  --ignore-not-found
```

何も表示されなければ、`attendance-secrets`はまだ作成されていません。次の手順へ進みます。

`attendance-secrets`が表示された場合は、以前の作業で作成したSecretが残っています。次の作成コマンドを実行しません。

既存のSecretがある状態で`kubectl create -f 02-secret.yaml`を実行すると、`AlreadyExists`エラーになります。また、既存のPVCにあるMariaDBは、初回起動時に使用したパスワードを保持している可能性があります。Secretだけを削除・変更すると、Spring BootからMariaDBへ接続できなくなるため、受講者の判断で上書きや削除を行いません。

平文のSecret YAMLを作業フォルダに残さないよう、workstation上の`02-secret.yaml`を削除します。

```bash
rm 02-secret.yaml
test ! -e 02-secret.yaml && echo "02-secret.yamlを削除しました。"
```

削除を確認してから講師へ連絡し、指示があるまで次の手順へ進まないでください。

### 12-2. YAMLからSecretを作成する

`attendance-secrets`が表示されなかった場合だけ、`02-secret.yaml`からSecretを作成します。

作成前に、プレースホルダーが残っていないことをもう一度確認します。

```bash
grep -n "CHANGE_ME_" 02-secret.yaml
```

何も表示されない場合だけ、次のコマンドを実行してください。1行でも表示された場合はSecretを作成せず、`02-secret.yaml`の該当箇所を研修用パスワードへ変更します。

```bash
kubectl create -f 02-secret.yaml
```

作成に成功すると、次のように表示されます。

```text
secret/attendance-secrets created
```

### 12-3. 作成結果を確認してSecret YAMLを削除する

```bash
kubectl get secret attendance-secrets -n attendance
kubectl describe secret attendance-secrets -n attendance
```

`DATA`が`5`であり、`Data`欄に次の5個のキーが表示されることを確認します。

- `APP_SEED_ADMIN_PASSWORD`
- `APP_SEED_USER_PASSWORD`
- `DB_PASSWORD`
- `MARIADB_PASSWORD`
- `MARIADB_ROOT_PASSWORD`

`kubectl describe secret`にはキー名と値のサイズだけが表示され、Secretの値は表示されません。この演習では、Secretの値を表示するコマンドは実行しません。

Secretが正しく作成されたことを確認したら、平文のSecret YAMLを作業フォルダに残さないように`02-secret.yaml`を削除します。

```bash
rm 02-secret.yaml
test ! -e 02-secret.yaml && echo "02-secret.yamlを削除しました。"
```

`02-secret.yamlを削除しました。`と表示されることを確認してください。削除されるのはworkstation上のYAMLファイルだけです。クラスタへ作成した`attendance-secrets`は削除されません。

これ以降、作業フォルダに残るYAMLは8個です。Secretを作り直す必要が生じた場合は、受講者の判断で既存Secretを変更せず、講師へ確認してください。

> MariaDBの`MARIADB_DATABASE`、`MARIADB_USER`、`MARIADB_PASSWORD`は、空のデータ領域を初期化するときに使用されます。PVC作成後にSecretだけを変更しても、MariaDB内部の既存パスワードは自動では変わりません。この演習中はSecretとPVCの組み合わせを維持してください。

---

## 13. MariaDBをデプロイする

MariaDBに必要なYAMLを反映します。

```bash
kubectl apply -f 01-configmap.yaml
kubectl apply -f 03-mariadb-service.yaml
kubectl apply -f 04-mariadb-pvc.yaml
kubectl apply -f 05-mariadb-statefulset.yaml
```

MariaDBが`Ready`になるまで待ちます。

```bash
kubectl rollout status statefulset/mariadb \
  -n attendance \
  --timeout=5m

kubectl get statefulset,pod,pvc \
  -n attendance
```

次を確認します。

- StatefulSet `mariadb`が`1/1`
- Pod `mariadb-0`が`1/1`
- PVC `mariadb-data`が`Bound`

`local-path`の`volumeBindingMode`が`WaitForFirstConsumer`の場合、StatefulSet作成前のPVCは`Pending`になります。MariaDB Pod作成後に`Bound`になれば正常です。

---

## 14. Spring BootアプリとIngressをデプロイする

MariaDBが`Ready`になった後、Spring Bootアプリを反映します。

```bash
kubectl apply -f 06-app-service.yaml
kubectl apply -f 07-app-deployment.yaml

kubectl rollout status deployment/attendance-app \
  -n attendance \
  --timeout=5m
```

Spring Bootアプリが`Ready`になった後、Ingressを反映します。

```bash
kubectl apply -f 08-ingress.yaml
```

全体を確認します。

```bash
kubectl get deployment,statefulset,pod,service,pvc,ingress \
  -n attendance

kubectl get endpointslice \
  -n attendance \
  -l kubernetes.io/service-name=attendance-app
```

Spring Bootのログに繰り返しエラーがないことを確認します。

```bash
kubectl logs deployment/attendance-app \
  -n attendance \
  --tail=100
```

AWSマネジメントコンソールで、ロードバランサー用EC2インスタンスのパブリックIPアドレスを確認します。

1. AWSマネジメントコンソールで「EC2」を開く
2. 左側のメニューから「インスタンス」を開く
3. 講師から指定されたロードバランサー用EC2インスタンスを選択する
4. インスタンスの詳細に表示される「パブリックIPv4アドレス」をコピーする

AWS上のworkstationへ戻り、確認したパブリックIPアドレスへ直接アクセスします。

```bash
curl -I http://LOAD_BALANCER_PUBLIC_IP/login
```

`LOAD_BALANCER_PUBLIC_IP`は、AWSマネジメントコンソールで確認した「パブリックIPv4アドレス」へ置き換えてください。

---

## 15. MariaDBのデータ保持を確認する

MariaDBへ確認用テーブルとデータを作成します。Secretの値は表示しません。

```bash
kubectl exec mariadb-0 \
  -n attendance \
  -- sh -c \
  'mariadb -u"$MARIADB_USER" -p"$MARIADB_PASSWORD" "$MARIADB_DATABASE" -e "
    CREATE TABLE IF NOT EXISTS persistence_check (
      id INT PRIMARY KEY,
      message VARCHAR(100) NOT NULL
    );
    REPLACE INTO persistence_check (id, message)
      VALUES (1, '\''before-pod-restart'\'');
    SELECT id, message FROM persistence_check;
  "'
```

`1`と`before-pod-restart`が表示されることを確認します。

MariaDB Podの所有者とPVCを確認します。

```bash
kubectl get pod mariadb-0 \
  -n attendance \
  -o jsonpath='{.metadata.ownerReferences[0].kind}{"\n"}'

kubectl get pvc mariadb-data -n attendance
```

所有者が`StatefulSet`、PVCが`Bound`であることを確認してから、MariaDB Podを作り直します。

```bash
kubectl delete pod mariadb-0 -n attendance

until kubectl get pod mariadb-0 \
  -n attendance \
  > /dev/null 2>&1; do
  sleep 2
done

kubectl wait \
  --for=condition=Ready \
  pod/mariadb-0 \
  -n attendance \
  --timeout=5m
```

Pod作成後、同じデータを再度取得します。

```bash
kubectl exec mariadb-0 \
  -n attendance \
  -- sh -c \
  'mariadb -u"$MARIADB_USER" -p"$MARIADB_PASSWORD" "$MARIADB_DATABASE" \
    -e "SELECT id, message FROM persistence_check;"'
```

Pod作り直し後も`1`と`before-pod-restart`が表示されれば、データはPVCへ保持されています。

> PVC `mariadb-data`とNamespace `attendance`は削除しないでください。

---

## エラー時に確認するコマンド

```bash
kubectl get pods -n attendance
kubectl get pvc -n attendance
kubectl get events -n attendance --sort-by=.lastTimestamp
kubectl describe pod mariadb-0 -n attendance
kubectl logs mariadb-0 -n attendance --tail=100
kubectl describe deployment attendance-app -n attendance
kubectl logs deployment/attendance-app -n attendance --tail=200
kubectl describe ingress attendance -n attendance
```

主な確認箇所：

- `ImagePullBackOff`：Docker Hubユーザー名、リポジトリ名、tag、Public設定
- PVCが`Pending`：StorageClass名、local-path-provisioner、PodのEvent
- MariaDBが起動しない：Secretのキー、PVC、MariaDBログ
- Spring Bootが起動しない：`prod`プロファイル、DB接続先、Secret、MariaDBの状態
- Ingressから接続できない：ロードバランサーのパブリックIPアドレス、IngressClass、ingress-nginx Controller、Service、EndpointSlice

## 完了確認

- [ ] AWS上のworkstationで作業した
- [ ] `~/attendance-management-k8s`へ9個のYAMLを作成した
- [ ] Docker Hubユーザー名を変更した
- [ ] StorageClass `local-path`とIngressClass `nginx`を使用した
- [ ] `02-secret.yaml`のプレースホルダーを研修専用のパスワードへ変更した
- [ ] `02-secret.yaml`からSecretを作成し、Gitへ登録せずworkstationから削除した
- [ ] MariaDBとSpring Bootアプリが`Ready`になった
- [ ] PVC `mariadb-data`が`Bound`になった
- [ ] AWSマネジメントコンソールでロードバランサーのパブリックIPアドレスを確認した
- [ ] Ingress経由で`/login`のHTTP応答を確認した
- [ ] MariaDB Podを作り直してもデータが残った

[前へ：Docker Hubへのpush](./05-dockerhub-push.md) ｜ [次へ：Kubernetes CI/CDデプロイ課題](./07-kubernetes-cicd-assignment.md)
