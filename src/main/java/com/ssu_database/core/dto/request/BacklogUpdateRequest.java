package com.ssu_database.core.dto.request;
import com.ssu_database.core.domain.Backlog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BacklogUpdateRequest {

    private String title;

    private String description;

    private Integer priority;

    private Backlog.BacklogStatus status;

}
