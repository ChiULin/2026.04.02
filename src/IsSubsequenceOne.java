public class IsSubsequenceOne { 
       public static void main(String[] args) {
        IsSubsequenceOne solution = new IsSubsequenceOne();
        String s = "abch";
        String t = "ahbgdchity";
        boolean result = solution.new Solution().isSubsequence(s, t);
        System.out.println("Is '" + s + "' a subsequence of '" + t + "'? " + result);
    }
    class Solution {
    public boolean isSubsequence(String s, String t) {

        int i = 0; // 指向 s

        for (int j = 0; j < t.length(); j++) {

            if (i < s.length() && s.charAt(i) == t.charAt(j)) {
                i++; // 找到一個就往前
            }
        }

        return i == s.length();
    }
}


}
