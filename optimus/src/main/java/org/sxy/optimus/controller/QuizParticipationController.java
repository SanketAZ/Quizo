package org.sxy.optimus.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.sxy.optimus.dto.quiz.QuizPreviewDTO;
import org.sxy.optimus.service.QuizParticipationService;
import org.sxy.optimus.utility.UserContextHolder;

import java.util.UUID;

@RestController
@Tag(name = "Quiz Participation", description = "APIs for quiz participants - view quiz details and questions during quiz session")
@RequestMapping("/api/quiz-participation")
public class QuizParticipationController {

    @Autowired
    private QuizParticipationService quizParticipationService;

    @GetMapping("/questions/{roomId}/{quizId}")
    @Operation(
            summary = "Get quiz preview for participant",
            description = "Fetches quiz preview with question IDs for a participant. User must be a member of the room."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quiz preview retrieved successfully",
                    content = @Content(schema = @Schema(implementation = QuizPreviewDTO.class))),
            @ApiResponse(responseCode = "403", description = "User not a member of the room"),
            @ApiResponse(responseCode = "404", description = "Room or Quiz not found")
    })
    public ResponseEntity<QuizPreviewDTO> fetchQuizQuestionsDetail(
            @Parameter(description = "Room ID", required = true) @PathVariable(name = "roomId") String roomId,
            @Parameter(description = "Quiz ID", required = true) @PathVariable(name = "quizId") String quizId){
        UUID userId = UUID.fromString(UserContextHolder.getUser().getId());
        QuizPreviewDTO res=quizParticipationService.getQuizParticipationPreview(UUID.fromString(roomId),UUID.fromString(quizId),userId);

        return ResponseEntity
                .ok()
                .body(res);
    }

}
