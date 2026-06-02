package com.example.attendance.util;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;

import java.io.File;
import java.nio.file.*;
import java.util.stream.*;

public class GitPushUtil {

    private static final String PROJECT = "C:/Users/10550/Desktop/attendance-system";
    private static final String TOKEN  = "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";
    private static final String REMOTE = "https://github.com/17745456/student-attendance.git";

    public static void main(String[] args) throws Exception {
        File root = new File(PROJECT);
        File gitDir = new File(root, ".git");

        // 删除旧 .git
        if (gitDir.exists()) deleteRecursive(gitDir);

        // 初始化仓库
        try (Git git = Git.init().setDirectory(root).call()) {
            System.out.println("Git 仓库初始化完成");

            // === 第1次提交 ===
            stage(git, root,
                "pom.xml", ".gitignore",
                "src/main/resources/application.yml",
                "database/init.sql",
                "src/main/resources/data.sql",
                "src/main/resources/static/css/custom.css");
            git.commit().setMessage("feat: 初始化项目 — Spring Boot 3.2 + Maven构建配置、多profile数据源、POI依赖").call();
            System.out.println("Commit 1/5 完成");

            // === 第2次提交 ===
            stageDir(git, root, "src/main/java/com/example/attendance/entity");
            stageDir(git, root, "src/main/java/com/example/attendance/repository");
            stageDir(git, root, "src/main/java/com/example/attendance/dto");
            stageDir(git, root, "src/main/java/com/example/attendance/util");
            git.commit().setMessage("feat: 数据模型层 — 6个JPA实体类、仓库接口、DTO、工具类").call();
            System.out.println("Commit 2/5 完成");

            // === 第3次提交 ===
            stageDir(git, root, "src/main/java/com/example/attendance/service");
            stageDir(git, root, "src/main/java/com/example/attendance/config");
            git.commit().setMessage("feat: 业务逻辑层 — 5组服务接口与实现、Spring Security权限配置、全局异常处理").call();
            System.out.println("Commit 3/5 完成");

            // === 第4次提交 ===
            stageDir(git, root, "src/main/java/com/example/attendance/controller");
            git.commit().setMessage("feat: Web控制层 — 8个Controller(登录/仪表盘/学生/课程/考勤/请假/导出/用户管理)").call();
            System.out.println("Commit 4/5 完成");

            // === 第5次提交 ===
            stageDir(git, root, "src/main/resources/templates");
            stage(git, root, "src/main/java/com/example/attendance/AttendanceSystemApplication.java");
            stageDir(git, root, "src/test");
            stage(git, root, "README.md");
            git.commit().setMessage("docs: 前端视图与文档 — 16个Thymeleaf模板、导航栏组件、单元测试、README(姓名+学号)").call();
            System.out.println("Commit 5/5 完成");

            // 设置远程仓库
            git.remoteAdd().setName("origin").setUri(new org.eclipse.jgit.transport.URIish(REMOTE)).call();

            // 推送到远程 (force push 覆盖远程所有内容)
            Iterable<PushResult> results = git.push()
                .setCredentialsProvider(new UsernamePasswordCredentialsProvider("17745456", TOKEN))
                .setForce(true)
                .setRemote("origin")
                .add("refs/heads/master:refs/heads/main")
                .call();

            for (PushResult r : results) {
                for (RemoteRefUpdate u : r.getRemoteUpdates()) {
                    System.out.println("Push: " + u.getRemoteName() + " -> " + u.getStatus());
                }
            }
            System.out.println("推送完成！共 5 次提交已上传到 GitHub");
        }
    }

    private static void stage(Git git, File root, String... paths) throws Exception {
        for (String p : paths) {
            File f = new File(root, p);
            if (f.exists()) {
                if (f.isDirectory()) {
                    stageDir(git, root, p);
                } else {
                    git.add().addFilepattern(toGitPath(p)).call();
                }
            }
        }
    }

    private static void stageDir(Git git, File root, String dir) throws Exception {
        File d = new File(root, dir);
        if (!d.exists() || !d.isDirectory()) return;
        try (Stream<Path> stream = Files.walk(d.toPath())) {
            stream.filter(Files::isRegularFile)
                .map(p -> root.toPath().relativize(p))
                .forEach(p -> {
                    try {
                        git.add().addFilepattern(toGitPath(p.toString())).call();
                    } catch (Exception ignored) {}
                });
        }
    }

    private static String toGitPath(String path) {
        return path.replace("\\", "/");
    }

    private static void deleteRecursive(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) deleteRecursive(c);
        }
        f.delete();
    }
}
