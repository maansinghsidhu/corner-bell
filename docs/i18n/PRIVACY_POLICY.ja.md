# プライバシーポリシー — CornerBell

**発効日：** 2026年12月28日  
**パブリッシャー：** Northfield Software LTD (Maani Singh)  
**連絡先：** `support@northfieldsoftware.co.uk`  
**住所：** 89 Queens Head Road, Birmingham, United Kingdom

## 1. オフラインファーストアーキテクチャ
CornerBellは、ラウンドタイマー、ブラスベル合成、オーディオダッキング、マルコフコンボコールアウト、Roomキャンプログを**すべてデバイス上で100%ローカルに実行**し、強制的なアカウント登録やサードパーティ製広告トラッカーは一切ありません。

## 2. オプションのクラウド同期とAIコーチ
- **GoogleサインインとクラウドFirestore（オプション）：** 設定からサインインを選択した場合、カスタムラウンドプリセット、コンボデッキ、キャンプログは、デバイス間でデータを同期する目的のみで、Firebase Firestore（`fleet-04-maani`、データベース `corner-bell`）内のテナント分離されたユーザーレコード（`/users/{uid}/...`）に保存されます。
- **Firebase AIロジック（オプション）：** 「コーチプランを生成」をタップすると、構造化されたワークアウトプランを生成するためにトレーニングプロンプトがGemini 2.5 Flashに送信されます。プロンプトが販売されたり広告に使用されたりすることはありません。

## 3. 使用される権限
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`：画面がオフの間もラウンドベルと音声コールアウトを確実に動作させます。
- `POST_NOTIFICATIONS`：ロック画面のラウンドコントロール（一時停止、スキップ、停止）を表示します。

## 4. データの削除
アプリ内でいつでもローカルのキャンプログ、カスタムプリセット、またはコンボデッキを削除するか、サインアウトして `support@northfieldsoftware.co.uk` にメールを送信することで、アカウントデータの完全削除をリクエストできます。
