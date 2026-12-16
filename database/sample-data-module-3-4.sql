-- Sample data for module-3 and module-4 (the candidates table now also has
-- registered_at and visible). Run AFTER starting the app once, so the tables exist.
-- `visible` is a NOT NULL column (Java boolean), so it must be given a value here.

USE internships;

INSERT INTO internships (title, company, description, location, published) VALUES
('Java Developer Intern', 'Tech Corp', 'Build amazing Spring Boot applications', 'Amsterdam', true),
('Frontend Developer Intern', 'WebDev BV', 'Create responsive React applications', 'Rotterdam', true),
('Data Analyst Intern', 'Data Solutions', 'Analyze datasets and create visualizations', 'Utrecht', true),
('DevOps Intern', 'Cloud Systems', 'Learn CI/CD and cloud infrastructure', 'Eindhoven', false);

INSERT INTO candidates (name, email, field_of_study, registered_at, visible) VALUES
('Jan de Vries', 'jan@example.com', 'Computer Science', NOW(), true),
('Emma Jansen', 'emma@example.com', 'Data Science', NOW(), true),
('Lucas van Dam', 'lucas@example.com', 'Software Engineering', NOW(), false);
