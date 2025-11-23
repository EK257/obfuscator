import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Obfuscator {

    public static void main(String[] args) throws Exception {
        File file = new File("C:/Users/user/IdeaProjects/obf/src/Test.java");

        if (!file.exists()) {
            System.out.println("Файл не найден: " + file.getAbsolutePath());
            return;
        }
        String code = Files.readString(file.toPath());
        code = removeComments(code);
        code = minify(code);

        String oldName = findClassName(code);
        String newName = "A" + new Random().nextInt(100);
        code = code.replaceAll("\\b" + oldName + "\\b", newName);

        code = obfuscateVars(code);

        Path newPath = file.toPath().resolveSibling(newName + ".java");
        Files.writeString(newPath, code);

        System.out.println("Готово! Файл сохранён как: " + newPath);
    }

    private static String removeComments(String code) {
        return code.replaceAll("/\\*(?:.|[\\r\\n])*?\\*/", "").replaceAll("//.*", "");
    }

    private static String minify(String code) {
        code = code.replaceAll("\\s+", " ");
        code = code.replaceAll("\\s*([{}();=,+\\-*/<>!])\\s*", "$1");
        return code.trim();
    }

    private static String findClassName(String code) {
        Matcher m = Pattern.compile("class\\s+([A-Za-z_][A-Za-z0-9_]*)").matcher(code);
        if (!m.find()) throw new RuntimeException("Имя класса не найдено");
        return m.group(1);
    }

    private static String obfuscateVars(String code) {
        Matcher m = Pattern.compile("(?:int|double|float|long|String|char|boolean|var)\\s+([a-zA-Z_][a-zA-Z0-9_]*)").matcher(code);
        Set<String> vars = new LinkedHashSet<>();
        while (m.find()) vars.add(m.group(1));
        int index = 0;
        for (String var : vars) {
            String newName = "v" + index++;
            code = code.replaceAll("\\b" + var + "\\b", newName);
        }
        return code;
    }
}
