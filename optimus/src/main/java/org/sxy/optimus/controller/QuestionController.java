package org.sxy.optimus.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.sxy.optimus.dto.question.*;
import org.sxy.optimus.dto.quiz.QuizQuestionsAddResDTO;
import org.sxy.optimus.exception.UserIdMismatchException;
import org.sxy.optimus.service.QuestionService;
import org.sxy.optimus.utility.UserContextHolder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/questions")
@Tag(name = "Question", description = "APIs for managing quiz questions - add, update, and delete questions")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @PostMapping("/{userId}/{quizId}")
    @Operation(
            summary = "Add questions to quiz",
            description = "Adds multiple questions to a quiz in bulk. Only quiz owner can add questions."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Questions added successfully",
                    content = @Content(schema = @Schema(implementation = QuizQuestionsAddResDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid question data"),
            @ApiResponse(responseCode = "403", description = "User ID mismatch with authenticated user"),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<QuizQuestionsAddResDTO> addQuestion(
            @Parameter(description = "User ID of quiz owner", required = true) @PathVariable(name = "userId") UUID userId,
            @Parameter(description = "Quiz ID to add questions to", required = true) @PathVariable(name = "quizId") UUID quizId,
            @RequestBody @Valid List<@Valid QuestionRequestDTO> questions) {

        //checking userId in DTO and Principle User
        if(!userId.toString().equals(UserContextHolder.getUser().getId())){
            throw new UserIdMismatchException(userId.toString(), UserContextHolder.getUser().getId());
        }

        //Adding the questions
        QuizQuestionsAddResDTO resDTO = questionService.addQuestionsToQuiz(userId, quizId, questions);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resDTO);

    }

    @PutMapping("/{userId}/{questionId}")
    @Operation(
            summary = "Update a question",
            description = "Updates an existing question's content, options, or correct answer. Only quiz owner can update."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Question updated successfully",
                    content = @Content(schema = @Schema(implementation = QuestionUpdateResDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid question data"),
            @ApiResponse(responseCode = "403", description = "User ID mismatch with authenticated user"),
            @ApiResponse(responseCode = "404", description = "Question not found")
    })
    public ResponseEntity<QuestionUpdateResDTO> updateQuestion(
            @Parameter(description = "User ID of quiz owner", required = true) @PathVariable(name = "userId") UUID userId,
            @Parameter(description = "Question ID to update", required = true) @PathVariable(name = "questionId") UUID questionId,
            @RequestBody @Valid QuestionUpdateReqDTO question){

        //checking userId in DTO and Principle User
        if(!userId.toString().equals(UserContextHolder.getUser().getId())){
            throw new UserIdMismatchException(userId.toString(), UserContextHolder.getUser().getId());
        }

        //Updating the question
        QuestionUpdateResDTO updatedQuestion=questionService.updateQuestion(userId, questionId, question);
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(updatedQuestion);
    }

    @DeleteMapping
    @Operation(
            summary = "Delete questions from quiz",
            description = "Deletes multiple questions from a quiz. Only quiz owner can delete questions."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Questions deleted successfully",
                    content = @Content(schema = @Schema(implementation = QuestionDeleteResDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Not authorized to delete questions"),
            @ApiResponse(responseCode = "404", description = "Quiz or questions not found")
    })
    public ResponseEntity<QuestionDeleteResDTO> deleteQuestionsFromQuiz(
            @Parameter(description = "Quiz ID to delete questions from", required = true) @RequestParam("quizId") String quizId,
            @RequestBody @Valid QuestionDeleteReqDTO reqDTO) {
        UUID userId = UUID.fromString(UserContextHolder.getUser().getId());
        UUID quizID = UUID.fromString(quizId);

        QuestionDeleteResDTO response = questionService.deleteQuestions(userId,quizID,reqDTO);
        return ResponseEntity
                .ok()
                .body(response);
    }

}