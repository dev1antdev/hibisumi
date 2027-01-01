package app;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tables are named {@code <module>_<name>}. That makes a query on another module's table visible in the text
 * of the code and of the migrations.
 */
class TableOwnershipTest {

    private static final String JAVA = "src/main/java/app";
    private static final String MIGRATIONS = "src/main/resources/db/migration";
    private static final Pattern CREATE_TABLE =
            Pattern.compile("create\\s+table\\s+(?:if\\s+not\\s+exists\\s+)?\"?(\\w+)", Pattern.CASE_INSENSITIVE);

    @Test
    void modulesUseOnlyTheirOwnTables() throws IOException {
        assertThat(problems(Path.of(""))).isEmpty();
    }

    @Test
    void findsForeignAndMisnamedTables(@TempDir Path project) throws IOException {
        write(project, MIGRATIONS + "/first/V1__create.sql", "create table first_item (id int);");
        write(project, MIGRATIONS + "/second/V1__create.sql", "create table item (id int references first_item);");
        write(project, JAVA + "/first/Items.java", "\"select * from first_item\"");
        write(project, JAVA + "/second/Query.java", "\"select * from first_item\"");

        assertThat(problems(project)).containsExactlyInAnyOrder(
                "second/V1__create.sql creates item, expected a name starting with second_",
                "second/V1__create.sql uses first_item",
                "second/Query.java uses first_item");
    }

    private static List<String> problems(Path project) throws IOException {
        var tables = new ArrayList<String[]>();
        var problems = new ArrayList<String>();
        var migrations = files(project.resolve(MIGRATIONS));
        for (var file : migrations) {
            var created = CREATE_TABLE.matcher(Files.readString(file.path));
            while (created.find()) {
                tables.add(new String[] {file.module, created.group(1)});
                if (!created.group(1).startsWith(file.module + "_")) {
                    problems.add("%s creates %s, expected a name starting with %s_".formatted(file, created.group(1), file.module));
                }
            }
        }
        var all = new ArrayList<>(migrations);
        all.addAll(files(project.resolve(JAVA)));
        for (var file : all) {
            var text = Files.readString(file.path);
            for (var table : tables) {
                if (!table[0].equals(file.module) && Pattern.compile("\\b" + table[1] + "\\b").matcher(text).find()) {
                    problems.add(file + " uses " + table[1]);
                }
            }
        }
        return problems;
    }

    private record ModuleFile(String module, Path path) {
        @Override
        public String toString() {
            return module + "/" + path.getFileName();
        }
    }

    /** Every file below {@code root/<module>}. */
    private static List<ModuleFile> files(Path root) throws IOException {
        if (!Files.isDirectory(root)) return List.of();
        try (var paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> root.relativize(path).getNameCount() > 1)
                    .map(path -> new ModuleFile(root.relativize(path).getName(0).toString(), path))
                    .toList();
        }
    }

    private static void write(Path project, String file, String text) throws IOException {
        Files.createDirectories(project.resolve(file).getParent());
        Files.writeString(project.resolve(file), text);
    }
}
