# 07 Kubernetes CI/CDデプロイ課題

[前へ：Kubernetes用YAMLの作成と手動デプロイ](./06-kubernetes-manifest-handson.md) ｜ [次へ：Kubernetes環境分離課題](./08-kubernetes-multitenant-handson.md)

## この課題について

この章は、手順どおりに操作するハンズオンではなく、これまでの学習内容を組み合わせる総合課題です。

第6章で作成して手動デプロイを確認したKubernetes用YAMLと、別の演習で構築したGitHub Actions、GitOps、Argo CDの環境を利用し、GitOps経由でKubernetesへデプロイできる構成を完成させてください。

このファイルには、課題の条件と完了基準だけを掲載します。Kubernetes用YAMLの完成例は第6章にありますが、GitHub Actions、GitOps、Argo CDをつなぐコマンド、具体的な作成手順、CI/CD構成の解答例は掲載しません。解答は、後日別ファイルで共有します。

## 課題のゴール

- アプリケーションリポジトリの`main`ブランチへのpushを起点にCIを実行する
- Spring Bootアプリの新しいimageをDocker Hubへpushする
- CIから別のGitOpsリポジトリにあるimage参照を更新する
- GitOpsリポジトリの状態をArgo CDからKubernetesへ反映する
- Ingressを経由して勤怠管理アプリケーションを利用できるようにする
- MariaDBのデータを永続化する

## 想定する全体構成

次の流れが完成後の構成です。

```text
アプリケーションリポジトリ
mainブランチへpush
        |
        v
既存のGitHub Actions
  |                         |
  | imageをbuildしてpush    | image参照を更新してpush
  v                         v
Docker Hub              別のGitOpsリポジトリ
Publicリポジトリ                 |
                                 v
                         既存のArgo CD
                                 |
                                 v
                         Kubernetesクラスタ
                         ├─ ingress-nginx
                         ├─ Spring Bootアプリ
                         ├─ MariaDB
                         └─ local-pathの永続ストレージ
```

この図は各仕組みの役割と処理の流れを示したものです。Kubernetesリソースは第6章の構成を基準にします。リポジトリ名、GitOpsリポジトリ内の配置、CIワークフローの構成方法は指定しません。

## 使用する既存環境

この課題では、次の環境が準備済みであることを前提とします。

- AWS EC2上へkubeadmで構築したKubernetesクラスタ
- 導入済みのingress-nginx
- ingress-nginxと連携済みで、AWSマネジメントコンソールからパブリックIPアドレスを確認できるロードバランサー
- 導入済みのlocal-path-provisioner
- 第5章までに使用した完成版Spring BootアプリとDockerfile
- Spring Bootアプリ用のDocker Hub Publicリポジトリ
- 第6章でworkstationの作業フォルダへ作成し、手動デプロイとデータ保持を確認したKubernetes用YAML
- 第6章で`02-secret.yaml`からクラスタへ作成し、workstation上のYAMLを削除した`attendance-secrets`
- `main`ブランチへのpushで動作する既存のGitHub Actionsワークフロー
- GitHubなどで管理されている、Kubernetes用YAMLを配置する既存のGitOpsリポジトリ
- GitOpsリポジトリを参照する既存のArgo CD環境

受講者ごとに独立した環境を使用します。namespaceなどは、受講者ごとの既存環境に合わせてください。

## 課題

上記の既存環境を利用し、次の要件をすべて満たすKubernetes CI/CD構成を完成させてください。

### 1. CIの流れ

- アプリケーションリポジトリの`main`ブランチへのpushを起点にする
- リポジトリ内のDockerfileを使用してSpring Bootアプリのimageを作成する
- 作成したimageを、自分のDocker Hub Publicリポジトリへpushする
- 今回作成したimageを以前のimageと区別できるtagを付ける
- Docker Hubの認証情報は、既存の方法で安全に扱う

使用するワークフロー名、Secrets名、imageのtagの付け方は指定しません。これまでの演習で作成したCI構成を利用してください。

### 2. GitOpsリポジトリの更新

- Kubernetesへ反映するYAMLを、既存のGitOpsリポジトリで管理する
- CIから、Spring Bootアプリのimage参照を新しく作成したimageへ更新する
- 更新結果をGitOpsリポジトリへpushする
- GitOpsリポジトリのimage参照を前回の値から更新し、Docker Hubへpushされた今回のimageと一致させる

完成状態を作るために、Kubernetes上のimage参照だけを手作業で書き換えてはいけません。GitOpsリポジトリを正しい状態へ更新し、その内容をデプロイへつなげてください。

### 3. Kubernetes上のアプリケーション

次の条件を満たすように、Spring BootアプリとMariaDBをデプロイしてください。

| 項目 | 条件 |
| --- | --- |
| Spring Bootアプリのimage | CIがDocker Hubへpushしたimage |
| Spring Bootアプリのレプリカ数 | 1 |
| MariaDBのimage | `mariadb:11.4` |
| MariaDBのレプリカ数 | 1 |
| MariaDBのデータ保存 | `local-path`を使用し、Podを作り直してもデータが残ること |
| 外部からのアクセス | AWSマネジメントコンソールで確認したロードバランサーのパブリックIPアドレスからingress-nginxを経由すること。Ingressに`host`は設定しない |
| Spring BootとMariaDBの接続 | Kubernetes上で読み書きできること |

第6章で作成したDeployment、StatefulSet、Service、ConfigMap、Secret参照、PVC、Ingressを土台にしてください。既存環境の規則に合わせて変更が必要な箇所は、要件を満たすように自分で判断してください。

### 4. Argo CDによるデプロイ

- 既存のArgo CD環境を使用する
- Argo CDが既存のGitOpsリポジトリにある対象YAMLを参照できるようにする
- GitOpsリポジトリへ反映された状態をKubernetesへデプロイする
- 最終的にArgo CD上で対象アプリケーションが`Synced`かつ`Healthy`になるようにする

Argo CDのApplication名、監視するパス、同期方法、同期オプションは指定しません。既存環境の構成に合わせてください。

### 5. アプリケーションの動作

ロードバランサーのパブリックIPアドレスを使用したIngressのURLからアプリケーションへアクセスし、少なくとも次の動作を確認してください。

- ログイン画面が表示される
- 一般ユーザーまたは管理者でログインできる
- 画面から登録したデータをMariaDBへ保存できる
- 保存したデータを画面から再度確認できる
- MariaDBのPodを作り直した後も、保存済みのデータを確認できる

## 秘密情報の扱い

この課題ではDocker HubのPublicリポジトリを使用します。次の情報をPublicリポジトリ、Docker image、チャット、画面キャプチャ、CIの公開ログへ掲載してはいけません。

- Docker HubのPersonal Access Token
- GitHub Secretsに登録した値
- `kubeconfig`の内容
- MariaDBのパスワード
- そのほかの認証情報

第6章と同じNamespaceを使用する場合は、第6章で作成済みの`attendance-secrets`を引き続き使用します。第6章の`02-secret.yaml`はクラスタへSecretを作成した後、workstationから削除済みです。NamespaceやSecret名を変更する場合は、DeploymentとStatefulSetが参照する名前・キーを合わせ、Argo CDで同期する前に対象NamespaceへSecretを安全に作成してください。平文の秘密値を含むYAMLはGitOpsリポジトリへ登録しません。

GitHub側の認証情報は、これまでの演習で使用した安全な方法に従ってください。誤って公開した場合は、値を削除するだけでなく、その認証情報を直ちに無効化して新しいものへ交換します。

## 指定しない項目

次の項目には、この課題共通の値を指定しません。受講者ごとの既存環境や、これまでの演習で採用した構成に合わせてください。

- アプリケーションリポジトリとGitOpsリポジトリの名前
- GitHub Actionsのワークフロー名と処理の分割方法
- `main`ブランチへ反映する変更内容
- Docker Hubのnamespace、リポジトリ名、tagの付け方
- Kubernetesのnamespace、リソース名、YAMLファイル名を既存環境に合わせて変更する場合の命名規則
- Argo CDのApplication名、監視パス、同期設定
- 認証情報の登録名と参照方法

## この課題に含めないこと

- AWS EC2やKubernetesクラスタの新規構築
- ingress-nginxやlocal-path-provisionerのインストール
- GitHub Actions、GitOps、Argo CDの基礎説明
- Java側の表示メッセージの変更
- 自動テストの追加
- ロールバック演習
- Worker Nodeの障害に備えたMariaDBの高可用性
- GitHub Actions、GitOps、Argo CDをつなぐ作業手順、コマンド、CI/CD構成の解答例

## 完了確認

次をすべて確認できたら課題完了です。

- [ ] アプリケーションリポジトリの`main`ブランチへのpushでCIが動作した
- [ ] 新しいSpring BootアプリのimageがDocker Hubへpushされた
- [ ] GitOpsリポジトリのYAMLにあるimage参照が前回の値から新しいimageへ更新された
- [ ] Argo CDで対象アプリケーションが`Synced`と表示された
- [ ] Argo CDで対象アプリケーションが`Healthy`と表示された
- [ ] Spring BootアプリとMariaDBのPodが正常に稼働している
- [ ] ロードバランサーのパブリックIPアドレスを使用したIngressのURLからログイン画面を表示できた
- [ ] アプリケーションからMariaDBへデータを保存し、再度表示できた
- [ ] MariaDBのPodを作り直した後も保存済みデータが残っていた
- [ ] 手作業によるKubernetes上だけの変更ではなく、GitOpsリポジトリが正しい完成状態になっている

## 講師による確認

提出用ファイル、画面キャプチャ、作業報告書は不要です。講師が受講者ごとの環境を確認します。

確認時に、次の状態をその場で示せるようにしてください。

- Docker Hubに対象のimageが存在する
- GitOpsリポジトリのimage参照が更新されている
- Argo CDが`Synced`かつ`Healthy`である
- Kubernetes上でSpring BootアプリとMariaDBが稼働している
- ロードバランサーのパブリックIPアドレスからIngressを経由してアプリケーションへログインできる
- MariaDBのPodを作り直してもデータが保持される

[前へ：Kubernetes用YAMLの作成と手動デプロイ](./06-kubernetes-manifest-handson.md) ｜ [次へ：Kubernetes環境分離課題](./08-kubernetes-multitenant-handson.md)
