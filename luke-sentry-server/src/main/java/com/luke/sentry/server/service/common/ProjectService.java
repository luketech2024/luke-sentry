package com.luke.sentry.server.service.common;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.luke.sentry.storage.entity.Project;
import com.luke.sentry.storage.repository.mapper.ProjectMapper;
import org.springframework.stereotype.Component;

@Component
public class ProjectService extends ServiceImpl<ProjectMapper, Project> {

}
