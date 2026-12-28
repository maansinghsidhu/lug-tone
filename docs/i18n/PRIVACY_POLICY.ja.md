# プライバシーポリシー — LugTone

**発効日:** 2026年12月28日  
**開発者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**パッケージID:** `com.northfield.lugtone`

## 1. ローカルファーストの音響処理（音声録音の保存なし）
LugToneは、ラジアルヘッドワークベンチで集音を開始したときにのみ、デバイスのマイク（`android.permission.RECORD_AUDIO`）にリアルタイムでアクセスします。音声サンプルは、トランジェントゲート付きFFTおよびゲーツェルDSPエンジンを使用してデバイスの揮発性メモリ内で厳格に処理され、基音 `(0,1)` およびラグ端 `(1,1)` の周波数を計算します。**LugToneが生のマイク音声を録音、保存、またはアップロードすることは一切ありません。**

## 2. オフラインストレージ
すべてのドラムキットプロファイル、打面および裏面Hzターゲット、ラグ測定値、ヘッド摩耗テンション変動ログは、Android RoomとDataStoreを使用してデバイス上にローカルに保存されます。いつでもローカルデータをエクスポートまたは削除できます。

## 3. オプションのGoogleサインインとクラウドキットボルト同期（Pro）
Android Credential ManagerおよびFirebase Authentication（`fleet-04-maani` 配下でテナント分離）を介したGoogleでのサインインは **100% オプション**であり、オフラインでドラムをチューニングする際に必須とされることはありません。サインインしてクラウドキットボルト同期を有効にすることを選択した場合、ユーザーID、表示メタデータ、保存されたキット/シェル/変動レコードは、プライベートなテナントスコープのCloud Firestoreパス（`/users/{uid}/...`）に保存されます。

## 4. オプションのAIヘッド＆スナッピーアドバイザー（Pro）
Androidフォトピッカーから選択した写真と測定されたシェルHz JSONとともにPro AI音響アドバイザーを呼び出すと、その画像と構造化されたシェルチューニングの概要がHTTPS経由でFirebase AI Logic（`gemini-2.5-flash`）に安全に送信され、チューニングターゲットと共振診断の生成のみに使用されます。写真がバックグラウンドでアクセスされることはありません。

## 5. Google Play Billing
アプリ内サブスクリプションおよび永続アンロック（`lugtone_pro_monthly`、`lugtone_pro_yearly`、`lugtone_pro_lifetime`）は、Google Play Billingによって独占的に処理されます。Northfield Software LTDは決済カードの詳細を収集または保存しません。

## 6. 連絡先と削除リクエスト
クラウドアカウントまたは同期されたデータの削除をリクエストするには、件名を `LugTone Data Deletion` として `maanindersinghsidhu@gmail.com` までメールをお送りください。