package com.recoia.interaction.mapper;

import com.recoia.interaction.dto.ConsultationResponse;
import com.recoia.interaction.dto.FeedbackResponse;
import com.recoia.interaction.dto.RatingResponse;
import com.recoia.interaction.entity.Consultation;
import com.recoia.interaction.entity.Feedback;
import com.recoia.interaction.entity.Rating;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InteractionMapper {

    RatingResponse toResponse(Rating rating);

    FeedbackResponse toResponse(Feedback feedback);

    ConsultationResponse toResponse(Consultation consultation);
}
