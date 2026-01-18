package org.sxy.optimus.controller.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.sxy.optimus.dto.question.QuestionDTO;
import org.sxy.optimus.dto.quiz.QuizDetailDTO;
import org.sxy.optimus.redis.dto.QuestionCacheDTO;
import org.sxy.optimus.dto.question.QuestionPositionDTO;
import org.sxy.optimus.redis.dto.QuizDetailCacheDTO;
import org.sxy.optimus.service.QuizService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/internal/v1/quiz")
@Tag(name = "Quiz Internal", description = "Internal APIs for inter-service communication - not for external use")
public class QuizInternalController {

    @Autowired
    private QuizService quizService;

    @GetMapping("/{quizId}/room/{roomId}/detail")
    @Operation(
            summary = "Get quiz details",
            description = "Fetches quiz details including metadata from cache. Used by other microservices."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quiz details retrieved successfully",
                    content = @Content(schema = @Schema(implementation = QuizDetailDTO.class))),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<QuizDetailDTO> getQuizDetail(
            @Parameter(description = "Quiz ID", required = true) @PathVariable UUID quizId,
            @Parameter(description = "Room ID", required = true) @PathVariable UUID roomId){

        QuizDetailDTO resDTO=quizService.getQuizDetail(roomId,quizId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(resDTO);

    }
    @GetMapping("/{quizId}/room/{roomId}/question-positions")
    @Operation(
            summary = "Get question positions",
            description = "Fetches question positions/sequence for a quiz. Used for displaying questions in order."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Question positions retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<List<QuestionPositionDTO>> getQuestionPosition(
            @Parameter(description = "Quiz ID", required = true) @PathVariable UUID quizId,
            @Parameter(description = "Room ID", required = true) @PathVariable UUID roomId,
            @Parameter(description = "Comma-separated sequence of question positions", required = true) @RequestParam("sequence") String sequence){
        List<QuestionPositionDTO> resDTO=quizService.getQuestionPosition(sequence, roomId,quizId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(resDTO);
    }

    @GetMapping("/{quizId}/room/{roomId}/question/{questionId}")
    @Operation(
            summary = "Get single question",
            description = "Fetches a single question by ID from cache. Used during quiz participation."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Question retrieved successfully",
                    content = @Content(schema = @Schema(implementation = QuestionDTO.class))),
            @ApiResponse(responseCode = "404", description = "Question not found")
    })
    public ResponseEntity<QuestionDTO> getQuestion(
            @Parameter(description = "Quiz ID", required = true) @PathVariable UUID quizId,
            @Parameter(description = "Room ID", required = true) @PathVariable UUID roomId,
            @Parameter(description = "Question ID", required = true) @PathVariable UUID questionId){
        QuestionDTO res=quizService.getQuestion(roomId,quizId, questionId);
        return ResponseEntity
                .ok()
                .body(res);
    }
}
