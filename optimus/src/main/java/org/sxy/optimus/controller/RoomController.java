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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.sxy.optimus.dto.PageRequestDTO;
import org.sxy.optimus.dto.PageResponse;
import org.sxy.optimus.dto.quiz.QuizDisplayDTO;
import org.sxy.optimus.dto.room.*;
import org.sxy.optimus.exception.MismatchException;
import org.sxy.optimus.exception.UserIdMismatchException;
import org.sxy.optimus.service.QuizService;
import org.sxy.optimus.service.RoomService;
import org.sxy.optimus.utility.UserContextHolder;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Room", description = "APIs for managing quiz rooms - create, update, assign quizzes, and manage room members")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @PostMapping
    @Operation(
            summary = "Create a new room",
            description = "Creates a new quiz room with basic details. The authenticated user becomes the room owner."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room created successfully",
                    content = @Content(schema = @Schema(implementation = RoomCreateResDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "User ID mismatch with authenticated user")
    })
    public ResponseEntity<RoomCreateResDTO> createRoom(@RequestBody RoomCreateReqDTO roomCreateReqDTO){
        //checking userId in DTO and Principle User
        if(!roomCreateReqDTO.getOwnerUserId().equals(UserContextHolder.getUser().getId())){
            throw new UserIdMismatchException(roomCreateReqDTO.getOwnerUserId(), UserContextHolder.getUser().getId());
        }

        //Create room
        RoomCreateResDTO createdRoom=roomService.createRoom(roomCreateReqDTO);

        return ResponseEntity.ok().body(createdRoom);
    }

    @PutMapping
    @Operation(
            summary = "Update room details",
            description = "Updates basic details of an existing room. Only the room owner can perform this action."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room updated successfully",
                    content = @Content(schema = @Schema(implementation = RoomUpdateResDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "User ID mismatch with authenticated user"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    public ResponseEntity<RoomUpdateResDTO> updateRoom(@RequestBody RoomUpdateReqDTO roomUpdateReqDTO){
        //checking userId in DTO and Principle User
        if(!roomUpdateReqDTO.getOwnerUserId().equals(UserContextHolder.getUser().getId())){
            throw new UserIdMismatchException(roomUpdateReqDTO.getOwnerUserId(), UserContextHolder.getUser().getId());
        }

        //update the room details
        RoomUpdateResDTO updateResDTO=roomService.updateRoom(roomUpdateReqDTO);

        return ResponseEntity.ok().body(updateResDTO);

    }

    @PostMapping("/{roomID}/add-quiz")
    @Operation(
            summary = "Assign quiz to room",
            description = "Assigns an existing quiz to a room. Only room owner can assign quizzes."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quiz assigned to room successfully",
                    content = @Content(schema = @Schema(implementation = AssignQuizToRoomResDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Room or Quiz not found")
    })
    public ResponseEntity<AssignQuizToRoomResDTO> addQuizToRoom(
            @Parameter(description = "Room ID", required = true) @PathVariable("roomID") String roomID,
            @RequestBody @Valid AssignQuizToRoomReqDTO assignQuizToRoomReqDTO
    ) {
        UUID userId=UUID.fromString(UserContextHolder.getUser().getId());
        UUID roomId=UUID.fromString(roomID);

        AssignQuizToRoomResDTO response=roomService.addQuizToRoom(userId,roomId,assignQuizToRoomReqDTO);

        return ResponseEntity
                .ok()
                .body(response);
    }

    @GetMapping("/owned")
    @Operation(
            summary = "Get owned rooms",
            description = "Retrieves paginated list of rooms owned by the authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rooms retrieved successfully")
    })
    public ResponseEntity<PageResponse<RoomDisplayDTO>> getOwnedRooms(
            @Parameter(description = "Page number (0-indexed)", example = "0") @RequestParam(defaultValue = "0") @Min(0) int pageNo,
            @Parameter(description = "Number of items per page (1-100)", example = "20") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int pageSize,
            @Parameter(description = "Field to sort by", example = "createdAt") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction: ASC or DESC", example = "DESC") @RequestParam(defaultValue = "DESC") @Pattern(regexp = "ASC|DESC") String sortOrder
    ) {
        UUID userId = UUID.fromString(UserContextHolder.getUser().getId());

        PageRequestDTO pageRequestDTO=PageRequestDTO.builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .sortBy(sortBy)
                .sortOrder(sortOrder)
                .build();

        PageResponse<RoomDisplayDTO> rooms = roomService.fetchOwnedRooms(
                userId, pageRequestDTO
        );

        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/joined")
    @Operation(
            summary = "Get joined rooms",
            description = "Retrieves paginated list of rooms the authenticated user has joined as a member."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rooms retrieved successfully")
    })
    public ResponseEntity<PageResponse<RoomDisplayDTO>> getJoinedRooms(
            @Parameter(description = "Page number (0-indexed)", example = "0") @RequestParam(defaultValue = "0") @Min(0) int pageNo,
            @Parameter(description = "Number of items per page (1-100)", example = "20") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int pageSize,
            @Parameter(description = "Field to sort by", example = "createdAt") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction: ASC or DESC", example = "DESC") @RequestParam(defaultValue = "DESC") @Pattern(regexp = "ASC|DESC") String sortOrder
    ){
        UUID userId = UUID.fromString(UserContextHolder.getUser().getId());
        PageRequestDTO pageRequestDTO=PageRequestDTO.builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .sortBy(sortBy)
                .sortOrder(sortOrder)
                .build();

        PageResponse<RoomDisplayDTO> rooms = roomService.fetchJoinedRooms(
                userId, pageRequestDTO
        );

        return ResponseEntity.ok(rooms);
    }

    @PostMapping("/{roomId}/users")
    @Operation(
            summary = "Add users to room",
            description = "Adds multiple users to a room as members. Only room owner can add users."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Not authorized to add users"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    public ResponseEntity<String> addUsersToRoom(
            @Parameter(description = "Room ID", required = true) @PathVariable("roomId") String roomId,
            @RequestBody AddUsersToRoomRequestDTO requestDTO){
        UUID userId=UUID.fromString(UserContextHolder.getUser().getId());
        String response=roomService.addUsersToRoom(userId,UUID.fromString(roomId),requestDTO);
        return ResponseEntity
                .ok()
                .body(response);
    }

    @DeleteMapping("/{roomId}/users")
    @Operation(
            summary = "Remove users from room",
            description = "Removes users from a room. Only room owner can remove users."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users removed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Not authorized to remove users"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    public ResponseEntity<String> removeRoomUsers(
            @Parameter(description = "Room ID", required = true) @PathVariable("roomId") String roomId,
            @RequestBody RemoveRoomUsersReqDTO requestDTO){
        UUID userId=UUID.fromString(UserContextHolder.getUser().getId());
        String response=roomService.removeRoomUsers(userId,UUID.fromString(roomId),requestDTO);
        return ResponseEntity
                .ok()
                .body(response);
    }

}
