package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class ActivityManager {
    public static void showActivities(String user, String type) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Optional<String> activities = getActivities(user);
            if (activities.isPresent()) {
                    ArrayNode activitiesArray = (ArrayNode) mapper.readTree(activities.get());
                int i = 0;
                for (JsonNode node : activitiesArray) {
                    i++;
                    String nodeType = node.get("type").toString().replace("\"", "");
                    if (type.equals("all") || nodeType.equals(type)) {
                        System.out.printf("%d. ",i);
                        switch (nodeType) {
                            case "CommitCommentEvent":
                                System.out.format("It's made a commit comment: %s\n",node.get("payload").get("comment"));
                                break;
                            case "CreateEvent":
                                if (node.get("payload").get("ref_type") != null) {
                                    System.out.printf("A %s was created with name %s",node.at("/payload/ref_type"),
                                            node.at("/payload/ref"));
                                } else {
                                    System.out.printf("A repository with name %s was created.", node.at("/repo/name"));
                                }
                                break;
                            case "DeleteEvent":
                                System.out.printf("A %s with name %s was deleted.",
                                        node.at("/payload/ref_type"), node.at("/payload/ref"));
                                break;
                            case "DiscussionEvent":
                                System.out.printf("A discussion was created.");
                                break;
                            case "ForkEvent":
                                System.out.printf("%s forks the repository %s", user,
                                        node.at("/repo/name"));
                                break;
                            case "GollumEvent":
                                System.out.printf("A wiki page of %s's was created or updated.",
                                        node.at("/repo/name"));
                                break;
                            case "IssueCommentEvent":
                                System.out.printf("An issue comment was %s: %s.", node.at("/payload/action"),
                                        node.at("/payload/comment/body"));
                                break;
                            case "PullRequestEvent":
                                System.out.printf("A pull request was %s on %s", node.at("/payload/action"),
                                        node.at("/repo/name"));
                                break;
                            case "IssuesEvent":
                                System.out.printf("An issue with title %s was %s.", node.at("/payload/issue/title"),
                                        node.at("/payload/action"));
                                break;
                            case "MemberEvent":
                                System.out.printf("A user with name %s was %s on %s repository."
                                        ,node.at("/payload/member/login"), node.at("/payload/action"),
                                        node.at("/repo/name"));
                                break;
                            case "PublicEvent":
                                System.out.printf("The repository %s was made public.",
                                        node.at("/repo/name"));
                                break;
                            case "PullRequestReviewEvent":
                                System.out.printf("A pull request review was %s and has as state %s, with description: " +
                                        "%s.", node.at("/payload/action"),
                                        node.at("/payload/review/state"),node.at("/payload/review/body"));
                                break;
                            case "PullRequestReviewCommentEvent":
                                System.out.printf("A comment about a pull request with title %s was made." +
                                        " It's description" + " say: %s",
                                        node.get("/payload/pull_request/title"), node.get("/payload/comment/body"));
                                break;
                            case "PushEvent":
                                System.out.printf("The repo %s was pushed on the branch %s",
                                        node.at("/repo/name"), node.at("/payload/ref"));
                                break;
                            case "ReleaseEvent":
                                System.out.printf("A release was %s with name %s and description %s.",
                                        node.at("/payload/action"), node.at("/payload/realease/name"),
                                        node.at("/payload/release/body"));
                                break;
                            case "WatchEvent":
                                System.out.printf("The repo %s was %s.", node.at("/repo/name"),
                                        node.at("/payload/action"));
                                break;
                        }
                        System.out.println();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private static Optional<String> getActivities(String user){
        Optional<String> activities = Optional.empty();
        try {
            HttpClient client = HttpClient.newBuilder().build();
            HttpRequest request = HttpRequest.newBuilder().GET()
                    .headers("Accept", "application/vnd.github+json", "X-GitHub-Api-Version", "2026-03-10")
                    .uri(URI.create(String.format("https://api.github.com/users/%s/events/public",user)))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                activities = Optional.of(response.body());
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        return activities;
    }
}
