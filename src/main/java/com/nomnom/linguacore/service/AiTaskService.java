package com.nomnom.linguacore.service;

import com.nomnom.linguacore.config.RabbitMQConfig;
import com.nomnom.linguacore.dto.response.AiTaskResponse;
import com.nomnom.linguacore.entity.AiTask;
import com.nomnom.linguacore.entity.Card;
import com.nomnom.linguacore.entity.User;
import com.nomnom.linguacore.exception.ResourceNotFoundException;
import com.nomnom.linguacore.exception.UnauthorizedException;
import com.nomnom.linguacore.repository.AiTaskRepository;
import com.nomnom.linguacore.repository.UserRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


@Service
public class AiTaskService {
    private final RabbitTemplate template;
    private final AiTaskRepository repository;
    private UserService userService;

    public AiTaskService(RabbitTemplate template, AiTaskRepository repository, UserService userService) {
        this.template = template;
        this.repository = repository;
        this.userService = userService;
    }


    public AiTaskResponse createExampleGenerationTask(Card card){

        AiTask task = new AiTask();
        task.setTaskType("EXAMPLE_GENERATION");
        task.setStatus("PENDING");
        task.setCard(card);
        task.setUser(userService.getCurrentUser());
        task.setRetryCount(0);

        AiTask savedTask = repository.save(task);

        template.convertAndSend(
                RabbitMQConfig.AI_TASK_QUEUE,
                savedTask.getId().toString()
        );

        return toResponse(savedTask);
    }
    private AiTask findOwnedAiTask(Long id) {
        AiTask ai = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AiTask not found: " + id));
        if (!ai.getUser().getId().equals(userService.getCurrentUser().getId())) {
            throw new ResourceNotFoundException("AiTask not found: " + id);
        }
        return ai;
    }
    public AiTaskResponse getTaskStatus(Long id){
        return toResponse(findOwnedAiTask(id));
    }

    private AiTaskResponse toResponse(AiTask task) {
        return new AiTaskResponse(
                task.getId(),
                task.getTaskType(),
                task.getStatus(),
                task.getCard() != null ? task.getCard().getId() : null,
                task.getResult(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
