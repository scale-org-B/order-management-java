# 08 課題：Namespaceで開発環境と運用環境を分離する

[前へ：Kubernetes CI/CDデプロイ課題](./07-kubernetes-cicd-assignment.md) ｜ [次へ：トラブルシューティング](./09-troubleshooting.md)

## 課題概要

第6章で動作確認したSpring Boot、MariaDB、Ingressの構成と、第7章で完成させたCI/CD構成を利用し、同じKubernetesクラスタ内に開発環境と運用環境を構築してください。

この章は総合課題です。実行コマンド、Kubernetes manifestの完成例、GitOpsリポジトリの編集手順、Argo CDの設定手順、解答例は掲載しません。これまでの演習で使用した方法を組み合わせ、以下の要件と完了条件を満たしてください。

## 前提条件

次の環境と構成が準備済みであることを前提とします。

- 第6章のSpring Boot、MariaDB、PVC、Ingressが正常に動作している
- 第7章のCI/CD課題が完了している
- Spring Bootアプリのimageを保存するDocker Hub Publicリポジトリがある
- Kubernetes用manifestを管理するGitOpsリポジトリがある
- GitOpsリポジトリを参照するArgo CD環境がある
- ingress-nginxとロードバランサーが連携済みである
- AWSマネジメントコンソールからロードバランサーのパブリックIPv4アドレスを確認できる
- local-path-provisionerとStorageClass `local-path`を使用できる

## 課題

次の要件をすべて満たす環境を完成させてください。

### 1. 開発環境と運用環境を分離する

- 開発環境のNamespaceを`attendance-dev`とする
- 運用環境のNamespaceを`attendance-prod`とする
- Spring Boot、MariaDB、Service、ConfigMap、Secret、PVC、Ingressを環境ごとに分ける
- Namespaceの対象になるリソースは、それぞれ対応するNamespaceへ配置する
- 開発環境と運用環境で同じリソース名を使用しても、別のリソースとして管理できる状態にする

### 2. GitOpsとArgo CDの管理単位を分ける

- 開発環境と運用環境を、GitOpsリポジトリ内の別々のpathで管理する
- Argo CDでは、開発環境と運用環境を別々のApplicationとして管理する
- 開発環境のApplicationは`attendance-dev`へデプロイする
- 運用環境のApplicationは`attendance-prod`へデプロイする
- 同じKubernetesリソースを複数のArgo CD Applicationから重複して管理しない
- 最終状態がGitOpsリポジトリへ反映され、Kubernetes上だけの手作業による変更を完成状態にしない

### 3. アプリケーション設定とSecretを分離する

- アプリケーション名やセッションCookieなど、環境を識別する設定を開発環境と運用環境で分ける
- 開発環境と運用環境で別々のSecretを使用する
- Spring BootとMariaDBが、同じNamespaceにある対応するSecretを参照する
- Secretの平文値をGitOpsリポジトリへ登録しない
- パスワード、Personal Access Token、`kubeconfig`の内容をCIログや提出用画面キャプチャへ表示しない

### 4. Ingressのアクセス先を分ける

- 開発環境と運用環境で同じingress-nginxとロードバランサーを使用する
- Ingressに`host`を設定しない
- 開発環境は次のURLからログイン画面を表示できるようにする

  `http://LOAD_BALANCER_PUBLIC_IP/dev/login`

- 運用環境は次のURLからログイン画面を表示できるようにする

  `http://LOAD_BALANCER_PUBLIC_IP/prod/login`

- `LOAD_BALANCER_PUBLIC_IP`には、AWSマネジメントコンソールで確認したロードバランサーの「パブリックIPv4アドレス」を使用する
- ログイン、画面遷移、登録、ログアウトを含むアプリケーション操作が、それぞれのpath配下で正常に動作する
- アプリケーションの稼働確認に使用するエンドポイントも、各環境のアクセスpathと整合させる

### 5. MariaDBの接続先とデータを分離する

- 開発環境と運用環境で別々のMariaDBを使用する
- Spring Bootは、同じNamespaceにあるMariaDB Serviceへ接続する
- 開発環境から運用環境のMariaDBへ接続しない
- 運用環境から開発環境のMariaDBへ接続しない
- 環境ごとに別々のPVCを使用する
- 開発環境で登録したデータが運用環境に表示されない
- 運用環境で登録したデータが開発環境に表示されない
- MariaDB Podを作り直しても、それぞれの環境に保存したデータが残る

### 6. 開発環境で確認したimageを運用環境へ反映する

- CIによる最初の反映先を開発環境にする
- 新しいimageを開発環境へ反映し、アプリケーションの動作を確認する
- 開発環境で確認した後に、同じimageを運用環境へ反映する
- 開発環境から運用環境へ反映するときにimageを再buildしない
- digest、または別のimageで上書きしない一意なtagを使用する
- 開発環境と運用環境のSpring Boot Podが、実体として同じimageを使用していることを確認する

## 制約と注意事項

- AWS EC2、Kubernetesクラスタ、ingress-nginx、local-path-provisionerを新規構築しない
- 第7章までに使用した既存のCI/CD、GitOps、Argo CD環境を利用する
- 既存のNamespace、PVC、Secret、Argo CD Applicationを、内容を確認せずに削除しない
- Secretの値をGitOpsリポジトリへcommitしない
- 運用環境へ反映する前に、開発環境で正常に動作することを確認する
- 運用環境用のimageを別途buildしない
- `attendance-prod`は研修上の運用環境であり、本番品質の高可用性、バックアップ、TLS、監視を実現したことにはならない
- local-path-provisionerは、Worker Node障害に対する高可用性やバックアップを提供しない
- Namespaceを分けるだけでは、ネットワーク通信、RBAC、Worker Node、Ingress Controller、StorageClassまで完全に分離されるわけではない

## この課題で指定しないこと

次の項目は、これまでの演習で使用した構成や受講者ごとの環境に合わせて決定してください。

- GitOpsリポジトリ内の具体的なファイル構成
- Kubernetes manifestの編集方法
- GitHub Actionsワークフローの実装方法
- Docker imageのtagを作成する方法
- GitOpsリポジトリを更新する方法
- Argo CD Applicationを作成・更新する方法
- Secretを安全に作成・管理する方法
- 動作確認に使用するコマンド

## 提出物

次の内容を講師が確認できる状態にしてください。

- 開発環境と運用環境を分けたGitOpsリポジトリの変更内容
- 開発環境と運用環境を管理する2つのArgo CD Application
- CIが開発環境のimage参照を更新したことが分かる実行結果
- 開発環境で確認したimageを運用環境へ反映したことが分かる記録
- 両環境で実際に使用しているSpring Boot imageの情報
- ロードバランサーのパブリックIPv4アドレスから両環境へアクセスできることが分かる確認結果
- 開発環境と運用環境でデータが分かれていることが分かる確認結果
- MariaDB Podを作り直した後もデータが残っていることが分かる確認結果
- Secretの平文値がGitOpsリポジトリに含まれていないことが分かる確認結果

提出物へパスワード、Personal Access Token、`kubeconfig`の内容を含めないでください。

## 完了条件

- [ ] `attendance-dev`と`attendance-prod`が作成されている
- [ ] 開発環境と運用環境が別々のGitOps pathで管理されている
- [ ] 開発環境と運用環境が別々のArgo CD Applicationで管理されている
- [ ] 両方のArgo CD Applicationが`Synced`かつ`Healthy`である
- [ ] 開発環境と運用環境で設定とSecretが分かれている
- [ ] `http://LOAD_BALANCER_PUBLIC_IP/dev/login`から開発環境へアクセスできる
- [ ] `http://LOAD_BALANCER_PUBLIC_IP/prod/login`から運用環境へアクセスできる
- [ ] 開発環境と運用環境でMariaDBとPVCが分かれている
- [ ] 開発環境と運用環境のデータが混ざっていない
- [ ] MariaDB Podを作り直しても、それぞれの環境のデータが残っている
- [ ] CIが最初に開発環境のimage参照を更新する
- [ ] 開発環境で確認した同じimageが運用環境へ反映されている
- [ ] 開発環境と運用環境のSpring Boot Podが同じimage実体を使用している
- [ ] Kubernetes上だけの手作業ではなく、GitOpsリポジトリが正しい完成状態になっている
- [ ] Secretの平文値がGitOpsリポジトリへcommitされていない

## 講師による確認

講師は、提出物と実環境を使用して次の内容を確認します。

- Namespace、GitOps path、Argo CD Applicationが開発環境と運用環境で分かれている
- 両方のApplicationが`Synced`かつ`Healthy`である
- ロードバランサーの同じパブリックIPv4アドレスから、`/dev/login`と`/prod/login`へアクセスできる
- 開発環境と運用環境の設定、Secret、MariaDB、PVC、データが分かれている
- CIが開発環境へ先に反映し、確認済みの同じimageが運用環境へ反映されている
- MariaDB Podを作り直しても保存済みデータが残る
- Secretの平文値がGitOpsリポジトリや提出物へ含まれていない

[前へ：Kubernetes CI/CDデプロイ課題](./07-kubernetes-cicd-assignment.md) ｜ [次へ：トラブルシューティング](./09-troubleshooting.md)
