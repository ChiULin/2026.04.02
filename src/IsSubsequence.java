public class IsSubsequence {
     //程式進入點
    public static void main(String[] args) {
        IsSubsequence solution  = new IsSubsequence();  //solution實體
        String s = "abc";
        String t = "ahbgdc";
        boolean result = solution.isSubsequence(s, t);
        System.out.println("Is '" + s + "' a subsequence of '" + t + "'? " + result);
    }
    public boolean isSubsequence(String s, String t) {
        int i = 0; // Pointer for s  左手
        int j = 0; // Pointer for t  右手
        while (i < s.length() && j < t.length()) { //判斷有沒有一樣的字,沒有超過最後一個字繼續比對
            if (s.charAt(i) == t.charAt(j)) {
                i++; // Move pointer in s if characters match  左手移動一格
            }
            j++; // Always move pointer in t 右手一直比對
        }
        return i == s.length(); // If we've matched all characters in s  回傳結果
    }
}
