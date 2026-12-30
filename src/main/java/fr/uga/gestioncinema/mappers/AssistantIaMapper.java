package fr.uga.gestioncinema.mappers;

import fr.uga.gestioncinema.configurations.MapperConfig;
import fr.uga.gestioncinema.dto.AssistantIaAskDto;
import org.mapstruct.Mapper;
import org.openapitools.model.AssistantIaAnswerOpenApiModel;
import org.openapitools.model.AssistantIaAskOpenApiModel;

/**
 * MapStruct mapper for assistant OpenAPI models and DTOs.
 */
@Mapper(config = MapperConfig.class)
public interface AssistantIaMapper {

    AssistantIaAskDto toDto(AssistantIaAskOpenApiModel model);

    AssistantIaAnswerOpenApiModel toOpenApiModel(AssistantIaAskDto dto);
}
