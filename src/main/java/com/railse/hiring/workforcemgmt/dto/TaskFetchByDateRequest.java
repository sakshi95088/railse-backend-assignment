package com.railse.hiring.workforcemgmt.dto;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;


import java.time.LocalDate;
import java.util.List;



@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Data
public class TaskFetchByDateRequest {

	private LocalDate startDate;
	private LocalDate endDate;
	private List<Long> assigneeIds;
	

}
