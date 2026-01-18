package org.sxy.optimus.controller.internal;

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
import org.sxy.optimus.dto.pojo.RoomUserDetails;
import org.sxy.optimus.service.RoomService;

import java.util.UUID;

@RestController
@RequestMapping("/api/internal/v1/room")
@Tag(name = "Room Internal", description = "Internal APIs for inter-service communication - not for external use")
public class RoomInternalController {

    @Autowired
    private RoomService roomService;

    @GetMapping("/{roomId}/user/{userId}/details")
    @Operation(
            summary = "Get room user details",
            description = "Fetches user details within a room context from cache. Used by other microservices."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User details retrieved successfully",
                    content = @Content(schema = @Schema(implementation = RoomUserDetails.class))),
            @ApiResponse(responseCode = "404", description = "Room or User not found")
    })
    public ResponseEntity<RoomUserDetails> getRoomUserDetail(
            @Parameter(description = "Room ID", required = true) @PathVariable UUID roomId,
            @Parameter(description = "User ID", required = true) @PathVariable UUID userId){
        RoomUserDetails resDTO=roomService.getRoomUsersDetailCache(roomId, userId);
        return ResponseEntity
                .ok(resDTO);
    }

}
