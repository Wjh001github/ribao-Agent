public class TestPassWord {

    public static boolean validatePassword(String password) {
        if (password.length() < 8) {
            return false;
        }

        boolean hasUpperCase = false;
        boolean hasLowerCase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpperCase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowerCase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecialChar = true;
            }
        }

        int count = 0;
        if (hasUpperCase) count++;
        if (hasLowerCase) count++;
        if (hasDigit) count++;
        if (hasSpecialChar) count++;

        return count >= 3;
    }


    public static String fuzzifyName(String name) {
        if (name.length() <= 2) {
            return "*" + name.substring(1);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(name.charAt(0));
            for (int i = 1; i < name.length() - 1; i++) {
                sb.append("*");
            }
            sb.append(name.charAt(name.length() - 1));
            return sb.toString();
        }
    }

    public static void main(String[] args) {
        System.out.println(fuzzifyName("张三")); // 输出: *三
        System.out.println(fuzzifyName("李四")); // 输出: *四
        System.out.println(fuzzifyName("王五六")); // 输出: 王*六
        System.out.println(fuzzifyName("张五六七")); // 输出: 王*六
    }


}
