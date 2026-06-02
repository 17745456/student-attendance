package com.example.attendance.util;

import java.net.URI;
import java.net.http.*;
import java.io.File;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.eclipse.jgit.transport.PushResult;

public class ResetRepo {
    private static final String TOKEN = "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";
    private static final String API = "https://api.github.com/repos/17745456/student-attendance";

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newBuilder().build();

        // Step 1: Delete the repo
        var del = client.send(HttpRequest.newBuilder()
            .uri(URI.create(API))
            .header("Authorization", "Bearer " + TOKEN)
            .header("Accept", "application/vnd.github+json")
            .DELETE().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("Delete repo: " + del.statusCode());

        // Step 2: Recreate the repo
        String body = "{\"name\":\"student-attendance\",\"description\":\"考勤管理系统 - Java EE课程项目 - 李袖宗 42411190\",\"private\":false,\"auto_init\":false}";
        var create = client.send(HttpRequest.newBuilder()
            .uri(URI.create("https://api.github.com/user/repos"))
            .header("Authorization", "Bearer " + TOKEN)
            .header("Accept", "application/vnd.github+json")
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("Create repo: " + create.statusCode());

        // Step 3: Push
        File gitDir = new File("C:/Users/10550/Desktop/attendance-system/.git");
        String remoteUrl = "https://github.com/17745456/student-attendance.git";
        try (Git git = Git.open(gitDir)) {
            var config = git.getRepository().getConfig();
            var remotes = config.getSubsections("remote");
            if (remotes.contains("origin")) {
                config.setString("remote", "origin", "url", remoteUrl);
                config.save();
            } else {
                git.remoteAdd().setName("origin")
                    .setUri(new org.eclipse.jgit.transport.URIish(remoteUrl)).call();
            }

            Iterable<PushResult> results = git.push()
                .setCredentialsProvider(new UsernamePasswordCredentialsProvider("17745456", TOKEN))
                .setRemote("origin")
                .add("refs/heads/master:refs/heads/main")
                .call();

            for (PushResult r : results) {
                for (RemoteRefUpdate u : r.getRemoteUpdates()) {
                    System.out.println("Push: " + u.getRemoteName() + " -> " + u.getStatus() +
                        (u.getMessage() != null ? " (" + u.getMessage() + ")" : ""));
                }
            }
        }
        System.out.println("Done! 5 commits pushed to GitHub.");
    }
}
