package com.example.attendance.util;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;

public class CreateRepo {
    public static void main(String[] args) throws Exception {
        String token = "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";

        // 先检查 repo 是否存在
        HttpClient client = HttpClient.newBuilder().build();
        HttpRequest check = HttpRequest.newBuilder()
            .uri(URI.create("https://api.github.com/repos/17745456/student-attendance"))
            .header("Authorization", "Bearer " + token)
            .header("Accept", "application/vnd.github+json")
            .GET().build();
        var resp = client.send(check, HttpResponse.BodyHandlers.ofString());
        System.out.println("Check status: " + resp.statusCode());

        if (resp.statusCode() == 404) {
            // 创建仓库
            String body = "{\"name\":\"student-attendance\",\"description\":\"考勤管理系统 - Java EE课程项目\",\"private\":false}";
            HttpRequest create = HttpRequest.newBuilder()
                .uri(URI.create("https://api.github.com/user/repos"))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/vnd.github+json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
            var cr = client.send(create, HttpResponse.BodyHandlers.ofString());
            System.out.println("Create status: " + cr.statusCode() + " body: " + cr.body().substring(0, Math.min(200, cr.body().length())));
        } else {
            System.out.println("Repo exists: " + resp.body().substring(0, Math.min(200, resp.body().length())));
        }
    }
}
