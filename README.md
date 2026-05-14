# MySQL 電子寵物系統

## 專案摘要

本專案是一個 Java 主控台電子寵物遊戲，並已整合 MySQL 作為資料儲存來源。使用者可以輸入玩家名稱、建立或選擇寵物，接著透過餵食、玩耍、休息、重新命名等操作改變寵物狀態。每次重要操作都會寫入 MySQL，讓下次執行程式時可以讀取先前的玩家與寵物資料。

## 重點註記

### 1. 程式入口

主要入口檔案是：

```text
src/App.java
```

`App.java` 負責處理主控台互動流程，包括：

- 輸入玩家名稱
- 選擇或新增寵物
- 顯示寵物狀態
- 處理選單操作
- 呼叫 `DatabaseManager` 讀取與儲存 MySQL 資料

### 2. MySQL 整合

資料庫邏輯集中在：

```text
src/DatabaseManager.java
```

這個類別負責：

- 建立 MySQL 連線
- 初始化資料表
- 新增或查詢玩家
- 新增、讀取、更新寵物狀態
- 寫入操作紀錄
- 查詢最近操作紀錄

目前預設連線資訊：

```java
jdbc:mysql://localhost:3306/1150513db
user: root
password: kiki1170
```

也可以用環境變數覆蓋：

```text
MYSQL_URL
MYSQL_USER
MYSQL_PASSWORD
```

### 3. 資料表設計

程式會自動建立以下資料表：

```text
players
```

儲存玩家資料。

```text
pet_status
```

儲存寵物目前狀態，例如名稱、飢餓、快樂、健康。

```text
action_logs
```

儲存每次操作紀錄，例如 `feed`、`play`、`rest`、`rename`、`exit`。

### 4. 存檔點

主要存檔點如下：

```java
databaseManager.createPet(playerId, petName);
```

新增寵物時會立刻寫入 MySQL。

```java
databaseManager.save(petStatus, actionName);
```

餵食、玩耍、休息、離開遊戲或遊戲結束時會更新寵物狀態，並新增一筆操作紀錄。

```java
databaseManager.renamePet(petStatus, newName);
```

重新命名寵物時會更新 MySQL。

### 5. 寵物狀態規則

寵物狀態類別是：

```text
src/PetStatus.java
```

狀態欄位：

- `hunger`: 飢餓值
- `happiness`: 快樂值
- `health`: 健康值

主要規則：

- 餵食會降低飢餓值，稍微增加快樂值
- 玩耍會增加快樂值，但也會增加飢餓值
- 休息會增加健康值，但也會稍微增加飢餓值
- 每回合會自動增加飢餓值、降低快樂值
- 飢餓太高或快樂太低時，健康值會下降
- 健康值歸零時遊戲結束

### 6. 專案依賴

MySQL JDBC driver 放在：

```text
lib/mysql-connector-j-9.7.0.jar
```

VS Code 設定檔 `.vscode/settings.json` 已將 `lib/**/*.jar` 加入 Java referenced libraries。

## 執行方式

### 編譯

```powershell
javac -encoding UTF-8 -cp "lib\mysql-connector-j-9.7.0.jar;src" -d bin src\App.java src\DatabaseManager.java src\PetStatus.java
```

### 執行

```powershell
java -cp "bin;lib\mysql-connector-j-9.7.0.jar" App
```

## 注意事項

- 執行前請確認 MySQL 已啟動。
- 請確認資料庫 `1150513db` 已存在。
- 若主控台中文顯示亂碼，可確認檔案是否以 UTF-8 儲存，並在 PowerShell 使用 UTF-8 編碼環境。
- 目前 `App.java` 畫面文字若出現亂碼，建議重新以 UTF-8 儲存或修正字串內容。
