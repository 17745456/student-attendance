package com.example.attendance.util;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.eclipse.jgit.transport.PushResult;

import java.io.File;

public class FinalPush {
    private static final String TOKEN = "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";

    public static void main(String[] args) throws Exception {
        File gitDir = new File("C:/Users/10550/Desktop/attendance-system/.git");

        try (Git git = Git.open(gitDir)) {
            // Push to a brand new branch
            Iterable<PushResult> results = git.push()
                .setCredentialsProvider(new UsernamePasswordCredentialsProvider("17745456", TOKEN))
                .setRemote("origin")
                .add("refs/heads/master:refs/heads/attendance-project")
                .call();

            for (PushResult r : results) {
                for (RemoteRefUpdate u : r.getRemoteUpdates()) {
                    System.out.println("Push master: " + u.getRemoteName() + " -> " + u.getStatus() +
                        (u.getMessage() != null ? " (" + u.getMessage() + ")" : ""));
                }
            }
        }
        System.out.println("Pushed master branch!");
    }
}
