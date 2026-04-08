import java.util.Scanner;

public class TreeGame {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 樹苗屬性
        int age = 0; // 年齡（天數）
        int health = 100; // 健康度 (0-100)
        int water = 50; // 水分 (0-100)
        int nutrition = 50; // 營養 (0-100)
        int growthStage = 0; // 成長階段 (0=種子, 1=幼苗, 2=小樹, 3=大樹)

        System.out.println("歡迎來到樹苗餵養遊戲！");
        System.out.println("您的目標是讓樹苗健康成長到大樹階段。");
        System.out.println("注意：水分和營養不足會影響健康。");

        while (health > 0 && growthStage < 3) {
            // 顯示狀態
            System.out.println("\n=== 樹苗狀態 ===");
            System.out.println("年齡: " + age + " 天");
            System.out.println("健康: " + health + "/100");
            System.out.println("水分: " + water + "/100");
            System.out.println("營養: " + nutrition + "/100");
            System.out.println("成長階段: " + getGrowthStageName(growthStage));

            // 用戶選擇行動
            System.out.println("\n選擇行動:");
            System.out.println("1. 澆水 (+20 水)");
            System.out.println("2. 施肥 (+20 營)");
            System.out.println("3. 等待一天 (成長但消耗資源)");
            System.out.println("4. 退出遊戲");
            System.out.print("輸入選擇 (1-4): ");

            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    water = Math.min(100, water + 20);
                    System.out.println("您澆了水！水分增加。");
                    break;
                case 2:
                    nutrition = Math.min(100, nutrition + 20);
                    System.out.println("您施了肥！營養增加。");
                    break;
                case 3:
                    // 等待一天
                    age++;
                    water = Math.max(0, water - 10);
                    nutrition = Math.max(0, nutrition - 10);
                    health = Math.max(0, health - (water < 20 ? 5 : 0) - (nutrition < 20 ? 5 : 0));

                    // 成長檢查
                    if (health > 80 && water > 40 && nutrition > 40) {
                        growthStage++;
                        System.out.println("樹苗成長了！現在是 " + getGrowthStageName(growthStage));
                    }
                    System.out.println("過了一天...");
                    break;
                case 4:
                    System.out.println("遊戲結束。");
                    return;
                default:
                    System.out.println("無效選擇，請重新輸入。");
                    break;
            }
        }

        if (health <= 0) {
            System.out.println("\n樹苗枯萎了！遊戲結束。");
        } else {
            System.out.println("\n恭喜！樹苗成長為大樹！遊戲勝利！");
        }

        scanner.close();
    }

    private static String getGrowthStageName(int stage) {
        switch (stage) {
            case 0: return "種子";
            case 1: return "幼苗";
            case 2: return "小樹";
            case 3: return "大樹";
            default: return "未知";
        }
    }
}