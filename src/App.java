import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        DatabaseManager databaseManager = new DatabaseManager();

        try {
            databaseManager.initialize();
        } catch (SQLException e) {
            System.out.println("資料庫初始化失敗。");
            System.out.println("錯誤訊息: " + e.getMessage());
            System.out.println("請確認 MySQL 已啟動，並檢查 MYSQL_URL、MYSQL_USER、MYSQL_PASSWORD 設定。");
            return;
        }

        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            System.out.println("=== MySQL 電子寵物系統 ===");
            System.out.print("請輸入玩家名稱: ");
            String playerName = scanner.nextLine().trim();
            int playerId = databaseManager.findOrCreatePlayer(playerName);

            PetStatus petStatus = choosePet(scanner, databaseManager, playerId);
            System.out.println("已從 MySQL 載入寵物資料。");

            while (petStatus.isAlive()) {
                printStatus(petStatus);
                printMenu();

                String input = scanner.nextLine().trim();
                String actionName = handleChoice(input, petStatus, databaseManager, scanner);

                if ("exit".equals(actionName)) {
                    databaseManager.save(petStatus, "exit");
                    System.out.println("寵物資料已儲存，程式結束。");
                    return;
                }

                if ("logs".equals(actionName) || "rename".equals(actionName) || "invalid".equals(actionName)) {
                    continue;
                }

                petStatus.nextTurn();
                databaseManager.save(petStatus, actionName);
                System.out.println("本回合資料已儲存到 MySQL。");
            }

            databaseManager.save(petStatus, "game_over");
            System.out.println("寵物健康歸零，遊戲結束。最後狀態已儲存到 MySQL。");
        } catch (SQLException e) {
            System.out.println("資料庫操作失敗。");
            System.out.println("錯誤訊息: " + e.getMessage());
        }
    }

    private static PetStatus choosePet(Scanner scanner, DatabaseManager databaseManager, int playerId)
            throws SQLException {
        while (true) {
            List<PetStatus> pets = databaseManager.loadPetsByPlayer(playerId);
            System.out.println();
            System.out.println("請選擇寵物:");

            for (int i = 0; i < pets.size(); i++) {
                PetStatus pet = pets.get(i);
                System.out.println((i + 1) + ". " + pet.getPetName()
                        + " | 飢餓: " + pet.getHunger()
                        + " | 快樂: " + pet.getHappiness()
                        + " | 健康: " + pet.getHealth());
            }

            System.out.println("N. 新增寵物");
            System.out.print("請輸入編號或 N: ");
            String input = scanner.nextLine().trim();

            if ("n".equalsIgnoreCase(input)) {
                System.out.print("請輸入新寵物名稱: ");
                String petName = scanner.nextLine().trim();
                return databaseManager.createPet(playerId, petName);
            }

            try {
                int selectedIndex = Integer.parseInt(input) - 1;
                if (selectedIndex >= 0 && selectedIndex < pets.size()) {
                    return pets.get(selectedIndex);
                }
            } catch (NumberFormatException e) {
                // 輸入不是數字時，讓迴圈重新詢問。
            }

            if (pets.isEmpty()) {
                System.out.println("目前沒有寵物，請輸入 N 建立一隻。");
            } else {
                System.out.println("輸入不正確，請重新選擇。");
            }
        }
    }

    private static void printStatus(PetStatus petStatus) {
        System.out.println();
        System.out.println("=== " + petStatus.getPetName() + " 狀態 ===");
        System.out.println("飢餓: " + petStatus.getHunger() + "/100");
        System.out.println("快樂: " + petStatus.getHappiness() + "/100");
        System.out.println("健康: " + petStatus.getHealth() + "/100");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("請選擇動作:");
        System.out.println("1. 餵食");
        System.out.println("2. 玩耍");
        System.out.println("3. 休息");
        System.out.println("4. 查看最近紀錄");
        System.out.println("5. 儲存並離開");
        System.out.println("6. 重新命名寵物");
        System.out.print("請輸入 1-6: ");
    }

    private static String handleChoice(
            String input,
            PetStatus petStatus,
            DatabaseManager databaseManager,
            Scanner scanner)
            throws SQLException {
        switch (input) {
            case "1":
                petStatus.feed();
                System.out.println("你餵了寵物。");
                return "feed";
            case "2":
                petStatus.play();
                System.out.println("你和寵物玩耍。");
                return "play";
            case "3":
                petStatus.rest();
                System.out.println("寵物休息了一下。");
                return "rest";
            case "4":
                printRecentLogs(databaseManager, petStatus.getId());
                return "logs";
            case "5":
                return "exit";
            case "6":
                renamePet(scanner, petStatus, databaseManager);
                return "rename";
            default:
                System.out.println("輸入不正確，請輸入 1-6。");
                return "invalid";
        }
    }

    private static void renamePet(Scanner scanner, PetStatus petStatus, DatabaseManager databaseManager)
            throws SQLException {
        System.out.print("請輸入新的寵物名稱: ");
        String newName = scanner.nextLine().trim();
        databaseManager.renamePet(petStatus, newName);
        System.out.println("寵物名稱已更新為: " + petStatus.getPetName());
    }

    private static void printRecentLogs(DatabaseManager databaseManager, int petId) throws SQLException {
        List<String> logs = databaseManager.loadRecentLogs(petId, 5);
        System.out.println();
        System.out.println("=== 最近 5 筆紀錄 ===");

        if (logs.isEmpty()) {
            System.out.println("目前沒有紀錄。");
            return;
        }

        for (String log : logs) {
            System.out.println(log);
        }
    }
}
