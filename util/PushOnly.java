package com.example.attendance.util;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.eclipse.jgit.transport.PushResult;

import java.io.File;

public class PushOnly {
    private static final String TOKEN = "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";
    private static final String REMOTE = "https://github.com/17745456/student-attendance.git";

    public static void main(String[] args) throws Exception {
        File gitDir = new File("C:/Users/10550/Desktop/attendance-system/.git");
        try (Git git = Git.open(gitDir)) {
            // 确保 remote 存在，不存在则添加
            var config = git.getRepository().getConfig();
            var remotes = config.getSubsections("remote");
            boolean hasOrigin = false;
            for (String r : remotes) {
                if ("origin".equals(r)) { hasOrigin = true; break; }
            }
            if (!hasOrigin) {
                git.remoteAdd().setName("origin").setUri(new org.eclipse.jgit.transport.URIish(REMOTE)).call();
                System.out.println("添加远程仓库 origin");
            }

            // Force push
            Iterable<PushResult> results = git.push()
                .setCredentialsProvider(new UsernamePasswordCredentialsProvider("17745456", TOKEN))
                .setForce(true)
                .setRemote("origin")
                .add("refs/heads/master:refs/heads/main")
                .call();

            for (PushResult r : results) {
                for (RemoteRefUpdate u : r.getRemoteUpdates()) {
                    System.out.println("Push: " + u.getRemoteName() + " -> " + u.getStatus() +
                        (u.getMessage() != null ? " (" + u.getMessage() + ")" : ""));
                }
            }
            System.out.println("推送完成！");
        }
    }
}
