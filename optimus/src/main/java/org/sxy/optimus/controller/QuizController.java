package org.sxy.optimus.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.sxy.optimus.dto.PageRequestDTO;
import org.sxy.optimus.dto.PageResponse;
import org.sxy.optimus.dto.question.QuestionDTO;
import org.sxy.optimus.dto.question.QuestionDeleteReqDTO;
import org.sxy.optimus.dto.question.QuestionDeleteResDTO;
import org.sxy.optimus.dto.quiz.*;
import org.sxy.optimus.exception.UserIdMismatchException;
import org.sxy.optimus.service.QuizService;
import org.sxy.optimus.utility.UserContextHolder;

import java.util.UUID;

@RestController
@RequestMapping("/api/quizzes")
@Tag(name = "Quiz", description = "APIs for quiz management - create, update, schedule, and manage quiz questions")
public class QuizController {

    @Autowired
    private QuizService quizService;

    @PostMapping
    @Operation(
            summary = "Create a new quiz",
            description = "Creates a new quiz with title and description. The authenticated user becomes the quiz creator."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quiz created successfully",
                    content = @Content(schema = @Schema(implementation = QuizCreatedDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "User ID mismatch with authenticated user")
    })
    public ResponseEntity<QuizCreatedDTO> createQuiz(@RequestBody @Valid QuizCreateDTO quizCreateDTO) {

        //checking userId in DTO and Principle User
        if (!quizCreateDTO.getCreatorUserId().equals(UserContextHolder.getUser().getId())) {
            throw new UserIdMismatchException(quizCreateDTO.getCreatorUserId(), UserContextHolder.getUser().getId());
        }

        //creating quiz
        QuizCreatedDTO quizCreatedDTO = quizService.createQuiz(quizCreateDTO);

        return ResponseEntity.ok().body(quizCreatedDTO);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update quiz details",
            description = "Updates quiz title and description. Only the quiz creator can perform this action."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quiz updated successfully",
                    content = @Content(schema = @Schema(implementation = QuizUpdateResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "User ID mismatch with authenticated user"),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<QuizUpdateResponseDTO> updateQuiz(
            @Parameter(description = "Quiz ID", required = true) @PathVariable(name = "id") String id,
            @RequestBody @Valid QuizUpdateRequestDTO quizUpdateRequestDTO) {
        //checking userId in DTO and Principle User
        if (!quizUpdateRequestDTO.getCreatorUserId().equals(UserContextHolder.getUser().getId())) {
            throw new UserIdMismatchException(quizUpdateRequestDTO.getCreatorUserId(), UserContextHolder.getUser().getId());
        }

        //Updating the quiz details
        QuizUpdateResponseDTO quizUpdateResponseDTO = quizService.updateQuiz(id, quizUpdateRequestDTO);

        return ResponseEntity.ok().body(quizUpdateResponseDTO);
    }

    @GetMapping("/{quizId}/questions")
    @Operation(
            summary = "Get quiz questions for owner",
            description = "Retrieves paginated list of questions in a quiz. Only accessible by quiz owner."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Questions retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Not authorized to view questions"),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<PageResponse<QuestionDTO>> fetchQuizQuestionsForOwner(
            @Parameter(description = "Quiz ID", required = true) @PathVariable("quizId") String quizId,
            @Parameter(description = "Page number (0-indexed)", example = "0") @RequestParam(value = "pageNo", defaultValue = "0") int pageNo,
            @Parameter(description = "Number of items per page", example = "20") @RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
            @Parameter(description = "Field to sort by", example = "createdAt") @RequestParam(value = "sortBy", defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction: ASC or DESC", example = "DESC") @RequestParam(value = "sortOrder", defaultValue = "DESC") @Pattern(regexp = "ASC|DESC") String sortOrder) {

        UUID userId = UUID.fromString(UserContextHolder.getUser().getId());
        UUID quizID = UUID.fromString(quizId);
        PageRequestDTO pageRequestDTO=PageRequestDTO.builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .sortBy(sortBy)
                .sortOrder(sortOrder)
                .build();

        PageResponse<QuestionDTO> response = quizService.getQuizQuestionsForOwner(userId, quizID, pageRequestDTO);
        return ResponseEntity
                .ok()
                .body(response);
    }

    @GetMapping
    @Operation(
            summary = "Get owned quizzes",
            description = "Retrieves paginated list of quizzes created by the authenticated user. Can filter by room and status."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quizzes retrieved successfully")
    })
    public ResponseEntity<PageResponse<QuizDisplayDTO>> fetchOwnedQuizzes(
            @Parameter(description = "Page number (0-indexed)", example = "0") @RequestParam(value = "pageNo", required = false, defaultValue = "0") @Min(0) int pageNo,
            @Parameter(description = "Number of items per page (max 100)", example = "20") @RequestParam(value = "pageSize", required = false, defaultValue = "20") @Max(100) int pageSize,
            @Parameter(description = "Filter by room ID (optional)") @RequestParam(value = "roomId", required = false) String roomId,
            @Parameter(description = "Filter by quiz status (e.g., DRAFT, SCHEDULED, ACTIVE, COMPLETED)", required = true) @RequestParam(value = "status", required = true) String status,
            @Parameter(description = "Field to sort by", example = "createdAt") @RequestParam(value = "sortBy", required = false, defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction: ASC or DESC", example = "DESC") @RequestParam(value = "sortOrder", required = false, defaultValue = "DESC") @Pattern(regexp = "ASC|DESC") String sortOrder
    ) {
        UUID userId = UUID.fromString(UserContextHolder.getUser().getId());
        UUID roomID = roomId != null ? UUID.fromString(roomId) : null;
        PageRequestDTO pageRequestDTO=PageRequestDTO.builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .sortBy(sortBy)
                .sortOrder(sortOrder)
                .build();
        PageResponse<QuizDisplayDTO> response=quizService.fetchOwnedQuizzes(userId, roomID, status, pageRequestDTO);
        return ResponseEntity
                .ok()
                .body(response);
    }

    @GetMapping("/joined")
    @Operation(
            summary = "Get joined quizzes",
            description = "Retrieves paginated list of quizzes the user can participate in via joined rooms."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quizzes retrieved successfully")
    })
    public ResponseEntity<PageResponse<QuizDisplayDTO>> fetchJoinedQuizzes(
            @Parameter(description = "Page number (0-indexed)", example = "0") @RequestParam(value = "pageNo", defaultValue = "0") @Min(0) int pageNo,
            @Parameter(description = "Number of items per page (1-100)", example = "20") @RequestParam(value = "pageSize", defaultValue = "20") @Min(1) @Max(100) int pageSize,
            @Parameter(description = "Filter by room ID (optional)") @RequestParam(value = "roomId", required = false) String roomId,
            @Parameter(description = "Filter by quiz status (e.g., SCHEDULED, ACTIVE)", required = true) @RequestParam(value = "status") String status,
            @Parameter(description = "Field to sort by", example = "startTime") @RequestParam(value = "sortBy", defaultValue = "startTime") String sortBy,
            @Parameter(description = "Sort direction: ASC or DESC", example = "ASC") @RequestParam(value = "sortOrder", defaultValue = "ASC") @Pattern(regexp = "ASC|DESC") String sortOrder
    ) {
        UUID userId = UUID.fromString(UserContextHolder.getUser().getId());
        UUID roomUUID = roomId != null ? UUID.fromString(roomId) : null;

        PageRequestDTO pageRequestDTO = PageRequestDTO.builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .sortBy(sortBy)
                .sortOrder(sortOrder)
                .build();

        PageResponse<QuizDisplayDTO> response = quizService.fetchJoinedQuizzes(
                userId, roomUUID, status, pageRequestDTO
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{quizId}/start-time")
    @Operation(
            summary = "Set quiz start time",
            description = "Schedules the quiz by setting its start time. Changes quiz status from DRAFT to SCHEDULED."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Start time set successfully",
                    content = @Content(schema = @Schema(implementation = QuizStartTimeResDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid start time or quiz not in DRAFT status"),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<QuizStartTimeResDTO> setQuizStartTime(
            @Parameter(description = "Quiz ID", required = true) @PathVariable("quizId") String quizId,
            @RequestBody @Valid QuizStartTimeReqDTO reqDTO) {

        UUID userId = UUID.fromString(reqDTO.getCreatorUserId());
        UUID quizID = UUID.fromString(quizId);
        QuizStartTimeResDTO response = quizService.assignStartTimeToQuiz(quizID, reqDTO);
        return ResponseEntity
                .ok()
                .body(response);
    }

    @PostMapping("/{quizId}/question-sequence")
    @Operation(
            summary = "Update question sequence",
            description = "Updates the display order of questions in a quiz. Only quiz owner can modify sequence."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Question sequence updated successfully",
                    content = @Content(schema = @Schema(implementation = QuizQuestionSequenceDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid sequence data"),
            @ApiResponse(responseCode = "403", description = "Not authorized to modify quiz"),
            @ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    public ResponseEntity<QuizQuestionSequenceDTO> updateQuizQuestionsSequence(
            @Parameter(description = "Quiz ID", required = true) @PathVariable("quizId") String quizId,
            @RequestBody @Valid QuizQuestionSequenceDTO reqDTO) {
        UUID userId = UUID.fromString(UserContextHolder.getUser().getId());
        UUID quizID = UUID.fromString(quizId);
        QuizQuestionSequenceDTO response = quizService.updateQuizQuestionSequence(userId,quizID,reqDTO);
        return ResponseEntity
                .ok()
                .body(response);
    }
}