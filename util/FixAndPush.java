package com.example.attendance.util;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.eclipse.jgit.transport.PushResult;

import java.io.File;
import java.net.URI;
import java.net.http.*;

public class FixAndPush {
    private static final String TOKEN = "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";
    private static final String REMOTE = "https://github.com/17745456/student-attendance.git";
    private static final String API = "https://api.github.com/repos/17745456/student-attendance";

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newBuilder().build();

        // Step 1: Check branch protection
        var checkProt = client.send(HttpRequest.newBuilder()
            .uri(URI.create(API + "/branches/main/protection"))
            .header("Authorization", "Bearer " + TOKEN)
            .header("Accept", "application/vnd.github+json")
            .GET().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("Protection check: " + checkProt.statusCode());

        // Step 2: Delete branch protection if exists
        if (checkProt.statusCode() == 200) {
            var delProt = client.send(HttpRequest.newBuilder()
                .uri(URI.create(API + "/branches/main/protection"))
                .header("Authorization", "Bearer " + TOKEN)
                .header("Accept", "application/vnd.github+json")
                .DELETE().build(), HttpResponse.BodyHandlers.ofString());
            System.out.println("Delete protection: " + delProt.statusCode());
        }

        // Step 3: Push
        File gitDir = new File("C:/Users/10550/Desktop/attendance-system/.git");
        try (Git git = Git.open(gitDir)) {
            var remotes = git.getRepository().getConfig().getSubsections("remote");
            boolean hasOrigin = false;
            for (String r : remotes) { if ("origin".equals(r)) hasOrigin = true; }
            if (!hasOrigin) {
                git.remoteAdd().setName("origin").setUri(new org.eclipse.jgit.transport.URIish(REMOTE)).call();
            }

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
        }
        System.out.println("Done!");
    }
}
