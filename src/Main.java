import java.util.Scanner;


public class Main {
  public static void main(String[] args) {
    Scanner sc = new Scanner(System.in);
	String txt = sc.nextLine();
    int player1 = Integer.valueOf(txt);
      
	// 0=剪刀 1=石頭 2=布
    //int  = 0; 
    int player2 = (int)(Math.random() * 3);

    System.out.println(" player1 出: " + player1);
    System.out.println(" player2 出: " + player2);

    if (player1 == player2) {
      System.out.println(" 平手 ");
    } 
    else if ((player1 == 0 && player2 == 2) ||
             (player1 == 1 && player2 == 0) ||
             (player1 == 2 && player2 == 1)) {
      System.out.println(" player1 贏了 ");
    } 
    else {
      System.out.println(" player1 輸了 ");
    }
    sc.close();

  }
}