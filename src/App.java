import java.util.Scanner; // 引入Scanner類，用於從控制台讀取用戶輸入

public class App { // 定義App類，這是Java程序的入口點
    public static void main(String[] args) { // main方法，程序的起始點
        Scanner scanner = new Scanner(System.in); // 創建Scanner物件來讀取用戶輸入
        int hunger = 50; // 初始化飢餓度為50，範圍0-100，0表示最飢餓
        int happiness = 50; // 初始化快樂度為50，範圍0-100
        int health = 100; // 初始化健康度為100，範圍0-100

        System.out.println("歡迎來到電子雞餵養遊戲！"); // 顯示歡迎訊息
        System.out.println("你的小雞需要你的照顧。"); // 顯示遊戲說明

        while (health > 0) { // 遊戲主循環，只要健康度大於0就繼續
            System.out.println("\n小雞狀態："); // 顯示狀態標題
            System.out.println("飢餓度: " + hunger + "/100"); // 顯示當前飢餓度
            System.out.println("快樂度: " + happiness + "/100"); // 顯示當前快樂度
            System.out.println("健康度: " + health + "/100"); // 顯示當前健康度

            System.out.println("\n選擇行動："); // 顯示行動選項標題
            System.out.println("1. 餵食"); // 顯示餵食選項
            System.out.println("2. 玩耍"); // 顯示玩耍選項
            System.out.println("3. 檢查狀態"); // 顯示檢查狀態選項
            System.out.println("4. 退出遊戲"); // 顯示退出選項
            System.out.print("輸入選擇 (1-4): "); // 提示用戶輸入選擇

            int choice = scanner.nextInt(); // 讀取用戶的整數輸入作為選擇

            switch (choice) { // 根據用戶選擇執行不同行動
                case 1: // 如果選擇1（餵食）
                    if (hunger < 20) { // 檢查飢餓度是否已經很低（小於20）
                        System.out.println("小雞已經很飽了！"); // 如果飢餓度低，顯示已經飽了
                    } else { // 否則
                        hunger -= 20; // 減少飢餓度20點
                        if (hunger < 0) hunger = 0; // 確保飢餓度不低於0
                        System.out.println("你餵食了小雞！飢餓度減少。"); // 顯示餵食成功訊息
                    }
                    break; // 結束case 1
                case 2: // 如果選擇2（玩耍）
                    happiness += 20; // 增加快樂度20點
                    if (happiness > 100) happiness = 100; // 確保快樂度不超過100
                    System.out.println("你和小雞玩耍！快樂度增加。"); // 顯示玩耍成功訊息
                    break; // 結束case 2
                case 3: // 如果選擇3（檢查狀態）
                    System.out.println("檢查小雞狀態..."); // 顯示檢查訊息（實際上狀態已經在循環開始顯示）
                    break; // 結束case 3
                case 4: // 如果選擇4（退出遊戲）
                    System.out.println("遊戲結束。"); // 顯示結束訊息
                    return; // 退出main方法，結束程序
                default: // 如果輸入無效選擇
                    System.out.println("無效選擇，請重新輸入。"); // 顯示錯誤訊息
                    break; // 結束default case
            }

            // 模擬時間流逝，每回合後自動增加飢餓度，減少快樂度
            hunger += 10; // 飢餓度每回合增加10點
            if (hunger > 100) hunger = 100; // 確保飢餓度不超過100
            happiness -= 5; // 快樂度每回合減少5點
            if (happiness < 0) happiness = 0; // 確保快樂度不低於0

            // 健康度計算，根據飢餓度和快樂度調整健康度
            if (hunger > 80) { // 如果飢餓度超過80
                health -= 10; // 健康度減少10點
                System.out.println("小雞太飢餓了！健康度下降。"); // 顯示飢餓警告
            }
            if (happiness < 20) { // 如果快樂度低於20
                health -= 5; // 健康度減少5點
                System.out.println("小雞不快樂！健康度下降。"); // 顯示不快樂警告
            }
            if (health < 0) health = 0; // 確保健康度不低於0
        }

        System.out.println("小雞的健康度為0，遊戲結束。"); // 當健康度為0時，顯示遊戲結束訊息
        scanner.close(); // 關閉Scanner物件，釋放資源
    }
}
