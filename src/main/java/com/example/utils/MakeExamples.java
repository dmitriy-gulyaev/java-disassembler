package com.example.utils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

public class MakeExamples {

    private static final String srcDirJava = "src/main/java/";
    private static final String srcDirKotlin = "src/main/kotlin/";
    private static final String binDir = "target/classes/";
    private static final String outDir = "docs/examples/";

    public static void main(String[] args) throws IOException {

        try (var examplesIndex = new PrintWriter(Files.newOutputStream(Paths.get(outDir, "index.html")))) {
            examplesIndex.println("<!DOCTYPE html>");
            examplesIndex.println("<html>");
            examplesIndex.println("<head>");
            examplesIndex.println("<title>Examples of disassembled java classes</title>");
            examplesIndex.println("<link type=\"text/css\" rel=\"stylesheet\" href=\"../iceberg.css\"/>");
            examplesIndex.println("<style>ol {margin-left:20px} li {margin: 3px}</style>");
            examplesIndex.println("</head>");
            examplesIndex.println("<body><h2>Examples of disassembled classes</h2><ol>");
            Files.list(Paths.get(binDir)).sorted().forEach(path -> onEach(path, examplesIndex));
            examplesIndex.println("\n</ol>");
            examplesIndex.println("<div class='mainpage'><a href=\"..\\index.html\">Main page</a></div>");
            examplesIndex.println("</body></html>");
        }

    }

    private static void onEach(Path binClassPath, PrintWriter examplesIndex) {
        try {
            if (Files.isDirectory(binClassPath)) {
                return;
            }

            var binClassPathStr = binClassPath.getFileName().toString();
            var title = title(binClassPathStr);

            var htmlFileName = binClassPathStr.replace("Kt.class", ".html").replace(".class", ".html");

            if (htmlFileName.startsWith("_")) {
                return;
            }

            if (!htmlFileName.contains("$")) {
                examplesIndex.write(
                        "\n<li><a href=\"" + htmlFileName + "\">" + title + "</a></li>");
            } else {
                return;
            }

            System.out.println("Added to examples: " + binClassPath);
            var isKotlin = binClassPathStr.contains("Kotlin");

            var srcFile = isKotlin ?
                    new File(srcDirKotlin, binClassPathStr.replace("Kt.class", ".kt")) :
                    new File(srcDirJava, binClassPathStr.replace(".class", ".java"));

            var sourceFile = getSourceFile(srcFile);
            if (sourceFile == null) {
                return;
            }

            var out = new PrintWriter(new File(outDir, htmlFileName));
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>" + title + " - Example of disassembled code</title>");
            out.println("<link type=\"text/css\" rel=\"stylesheet\" href=\"../iceberg.css\"/>");
            out.println("<meta http-equiv=\"content-type\" content=\"text/html; charset=UTF-8\">");
            out.println("</head>");

            out.println("<body>");
            out.println("<h2>" + title + "</h2><hr/>");

            out.println(sourceFile.lines);

            out.println("<br/><h4>Bytecode:</h4>");

            printBinClass(out, binClassPath, false);
            var className = binClassPath.getFileName().toString().replace(".class", "");
            var clazz = MakeIndex.class.getClassLoader().loadClass(className);

            processNested(clazz.getPermittedSubclasses(), binClassPath, "permitted", out);
            processNested(clazz.getNestMembers(), binClassPath, "nested", out);

            if (sourceFile.comment.length() > 0) {
                out.println("<h4>Comment</h4>");
                out.println(sourceFile.comment.toString());
                out.println("<br/>");
            }

            out.println("<br/>");

            out.println("<div class='otherexm'><a href=\"..\\examples\\index.html\">Other examples</a></div>");
            out.println("<div class='mainpage'><a href=\"..\\index.html\">Main page</a></div>");

            out.println("</body></html>");
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void processNested(
            Class<?>[] classes,
            Path binClassPath,
            String type,
            PrintWriter printWriter) throws IOException {
        if (classes != null && classes.length > 1) {
            for (var nestedClass : classes) {
                if ("nested".equals(type) && !nestedClass.getName().contains("$")) {
                    continue;
                }
                var nested = binClassPath.getParent().resolve(nestedClass.getName() + ".class");
                System.out.println("  " + type + ": " + nested);
                printBinClass(printWriter, nested, true);
            }
        }
    }

    private static void printBinClass(PrintWriter out, Path clazzPath, boolean isNested) throws IOException {
        var container = clazzPath.getFileName().toString().replace('.', '_').toLowerCase();
        if (isNested) {
            out.println("<br/>");
        }
        out.println("<div id=\"" + container + "\" style=\"border:1px solid #000000\"></div>");
        out.println("<script src=\"../iceberg.min.js\"></script>");
        out.println("<script>");

        var bytes = Files.readAllBytes(clazzPath);
        var code = Base64.getEncoder().encodeToString(bytes);
        out.println("main(\"" + code + "\", true,\"" + container + "\");");

        out.println("</script>");
    }

    private static SourceFile getSourceFile(File srcFile) throws IOException {
        if (!srcFile.exists()) {
            return null;
        }

        final var lines = new StringBuilder();
        final var comment = new StringBuilder();

        lines.append("<h4>Source code:</h4>\r\n");
        lines.append("<table width=100% class=\"ct\">\r\n");
        int lineCounter = 0;
        try (var br = new BufferedReader(new FileReader(srcFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                lineCounter++;
                if (line.startsWith("//")) {
                    comment.append(line.substring(2));
                    comment.append(' ');
                    continue;
                }

                line = line.replace("<", "&lt;").replace("<", "&gt;");
                line = line.replaceAll(
                        "(record|sealed|permits|abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|final|finally|float|for|goto|if|implements|import|instanceof|int|interface|long|native|new|package|private|protected|public|return|short|static|strictfp|super|switch|synchronized|this|throw|throws|transient|try|void|volatile|while|fun) ",
                        "<b class=\"keyword\">$1</b> ");

                lines.append(String.format("<tr><td class=\"ln\">%s</td><td class=\"cl\">%s</td></tr>\r\n", lineCounter,
                        line));
            }
        }

        lines.append("</table>");
        return new SourceFile(comment, lines.toString());

    }

    private static String title(String binClassPath) {
        var name = binClassPath.replace("Kt.class", "").replace(".class", "");
        var sb = new StringBuilder();
        for (int i = 0; i < name.length(); i++) {

            char c = name.charAt(i);
            if (i > 0) {
                if (Character.isUpperCase(c)) {
                    sb.append(' ');
                    sb.append(Character.toLowerCase(c));
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    static class SourceFile {
        private final StringBuilder comment;
        private final String lines;

        public SourceFile(StringBuilder comment, String lines) {
            this.comment = comment;
            this.lines = lines;
        }
    }

}
