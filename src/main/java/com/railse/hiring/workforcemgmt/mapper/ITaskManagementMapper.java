
package com.railse.hiring.workforcemgmt.mapper;

import com.railse.hiring.workforcemgmt.dto.TaskManagementDto;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ITaskManagementMapper {

	ITaskManagementMapper INSTANCE = Mappers.getMapper(ITaskManagementMapper.class);

	// DTO to Model
	@Mapping(target = "startDate", source = "startDate")
	TaskManagement dtoToModel(TaskManagementDto dto);

	// Model to DTO
	@Mapping(target = "startDate", source = "startDate")
	TaskManagementDto modelToDto(TaskManagement model);

	// List mapper
	List<TaskManagementDto> modelListToDtoList(List<TaskManagement> modelList);

	// Optional: if you need conversion between LocalDate and Long
	default Long map(java.time.LocalDate date) {
		return date == null ? null : date.toEpochDay();
	}

	default java.time.LocalDate map(Long epochDay) {
		return epochDay == null ? null : java.time.LocalDate.ofEpochDay(epochDay);
	}
}

