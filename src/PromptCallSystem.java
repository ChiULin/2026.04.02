import java.util.ArrayList;
import java.util.Scanner;

public class PromptCallSystem {
    // 聯絡人名單
    static ArrayList<String> contacts = new ArrayList<>();

    public static void main(String[] args) {
        contacts.add("小明");
        contacts.add("小華");
        contacts.add("小美");

        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            System.out.println("===== 通知呼叫系統 =====");

            while (true) {
                printMenu();
                String input = scanner.nextLine().trim();

                switch (input) {
                    case "1":
                        System.out.println("已選擇: 緊急集合");
                        notifyAllContacts("請立刻集合。");
                        break;
                    case "2":
                        System.out.println("已選擇: 通知開會");
                        notifyAllContacts("請準備參加會議。");
                        break;
                    case "3":
                        System.out.println("已選擇: 測試通知");
                        notifyAllContacts("這是一則測試通知。");
                        break;
                    case "0":
                        System.out.println("結束系統。");
                        return;
                    default:
                        System.out.println("選項錯誤，請重新輸入。");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. 緊急集合通知");
        System.out.println("2. 開會通知");
        System.out.println("3. 測試通知");
        System.out.println("0. 離開系統");
        System.out.print("請輸入選項: ");
    }

    public static void notifyAllContacts(String message) {
        System.out.println("=== 通知結果 ===");
        for (String person : contacts) {
            System.out.println("通知 " + person + ": " + message);
        }
    }
}
