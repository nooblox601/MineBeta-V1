import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.util.zip.*;

public class Launcher {
    static void extract(String resource, File output) throws Exception {
        InputStream in = Launcher.class.getResourceAsStream(resource);
        if (in == null) throw new FileNotFoundException(resource);
        Files.copy(in, output.toPath(), StandardCopyOption.REPLACE_EXISTING);
        in.close();
    }

    static void extractNatives(File archive, File destination) throws Exception {
        ZipInputStream zip = new ZipInputStream(new FileInputStream(archive));
        ZipEntry entry;
        while ((entry = zip.getNextEntry()) != null) {
            if (!entry.isDirectory() &&
                entry.getName().toLowerCase().endsWith(".dll")) {
                File output = new File(destination,
                    new File(entry.getName()).getName());
                Files.copy(zip, output.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            }
            zip.closeEntry();
        }
        zip.close();
    }

    public static void main(String[] args) throws Exception {
        File self = new File(Launcher.class.getProtectionDomain()
            .getCodeSource().getLocation().toURI());

        File temp = Files.createTempDirectory("Nooblox-Beta181-").toFile();
        File natives = new File(temp, "natives");
        natives.mkdirs();

        String[] names = {
            "minecraft-original.jar",
            "lwjgl-2.9.4.jar",
            "lwjgl_util-2.9.4.jar",
            "jinput-2.0.5.jar",
            "jutils-1.0.0.jar",
            "lwjgl-platform-natives-windows.jar",
            "jinput-platform-natives-windows.jar"
        };

        List<File> jars = new ArrayList<File>();

        for (String name : names) {
            File output = new File(temp, name);
            extract("/payload/" + name, output);
            jars.add(output);
        }

        extractNatives(new File(temp, "lwjgl-platform-natives-windows.jar"), natives);
        extractNatives(new File(temp, "jinput-platform-natives-windows.jar"), natives);

        String separator = File.pathSeparator;
        StringBuilder classpath = new StringBuilder();

        for (File jar : jars) {
            if (classpath.length() > 0) classpath.append(separator);
            classpath.append(jar.getAbsolutePath());
        }

        File java = new File(System.getProperty("java.home"), "bin/java.exe");

        List<String> command = new ArrayList<String>();
        command.add(java.getAbsolutePath());
        command.add("-Dorg.lwjgl.librarypath=" + natives.getAbsolutePath());
        command.add("-Dnet.java.games.input.librarypath=" + natives.getAbsolutePath());
        command.add("-cp");
        command.add(classpath.toString());
        command.add("net.minecraft.client.Minecraft");
        command.addAll(Arrays.asList(args));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(self.getParentFile());
        builder.inheritIO();

        System.out.println("Iniciando Minecraft Beta 1.8.1...");
        int result = builder.start().waitFor();
        System.out.println("Minecraft finalizado. Codigo: " + result);
    }
}

