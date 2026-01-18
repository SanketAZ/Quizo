package org.sxy.optimus.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.sxy.optimus.service.QuizCacheLoaderService;
import org.sxy.optimus.service.RoomService;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/demo")
@Tag(name = "Demo", description = "Demo/Testing APIs for manual cache preloading - for development and testing purposes")
public class DemoController {

    @Autowired
    private QuizCacheLoaderService quizCacheLoaderService;

    @Autowired
    private RoomService roomService;

    @PostMapping("/preload/quiz/{quizId}/{roomId}")
    @Operation(
            summary = "Preload quiz to cache",
            description = "Manually preloads quiz data (questions, metadata) to Redis cache for testing."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quiz preloaded to cache successfully"),
            @ApiResponse(responseCode = "404", description = "Quiz or Room not found")
    })
    public ResponseEntity<String> preloadTheQuiz(
            @Parameter(description = "Quiz ID to preload", required = true) @PathVariable("quizId") UUID quizId,
            @Parameter(description = "Room ID the quiz belongs to", required = true) @PathVariable("roomId") UUID roomId){
        quizCacheLoaderService.preloadQuizToRedis(quizId,roomId);
        return ResponseEntity.ok().body("Quiz is uploaded to redis");

    }

    @PostMapping("/preload/users/{roomId}")
    @Operation(
            summary = "Preload room users to cache",
            description = "Manually preloads room user details to Redis cache with 30-minute TTL for testing."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room users preloaded to cache successfully"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    public ResponseEntity<String> preloadTheRoomUsers(
            @Parameter(description = "Room ID to preload users for", required = true) @PathVariable("roomId") UUID roomId){
        roomService.cacheRoomUsersDetailToRedis(roomId, Duration.ofMinutes(30));
        return ResponseEntity.ok().body("Room users are uploaded to redis");

    }

}
