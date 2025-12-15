package org.sxy.optimus.dto.room;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignQuizToRoomReqDTO {
    @NotEmpty(message = "Room id is required")
    private String roomId;

    @NotEmpty(message = "Quiz id is required")
    private String quizId;
}
