CREATE TABLE projects (
                          id          BIGSERIAL PRIMARY KEY,
                          name        VARCHAR(100) NOT NULL,
                          description TEXT,
                          created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE tasks (
                       id          BIGSERIAL PRIMARY KEY,
                       title       VARCHAR(150) NOT NULL,
                       description TEXT,
                       status      VARCHAR(20)  NOT NULL DEFAULT 'TODO',
                       priority    INT          NOT NULL DEFAULT 2,
                       due_date    DATE,
                       project_id  BIGINT       NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
                       created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
                       updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_tasks_project ON tasks(project_id);