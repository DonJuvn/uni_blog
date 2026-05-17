-- V11: Seed test data

-- Users (password = "password123" BCrypt encoded)
INSERT INTO users (id, email, username, password_hash, role, is_verified, is_banned) VALUES
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'admin@uniblog.com', 'admin', '$2a$10$.oT1iH2ky3igyGa2aS31/euCFlS7JLuJrwedUzGrShIy6ssn8pWfO', 'ADMIN', true, false),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'teacher@uniblog.com', 'prof_smith', '$2a$10$.oT1iH2ky3igyGa2aS31/euCFlS7JLuJrwedUzGrShIy6ssn8pWfO', 'TEACHER', true, false),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13', 'teacher2@uniblog.com', 'dr_jones', '$2a$10$.oT1iH2ky3igyGa2aS31/euCFlS7JLuJrwedUzGrShIy6ssn8pWfO', 'TEACHER', true, false),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'student@uniblog.com', 'alice_k', '$2a$10$.oT1iH2ky3igyGa2aS31/euCFlS7JLuJrwedUzGrShIy6ssn8pWfO', 'STUDENT', true, false),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'student2@uniblog.com', 'bob_m', '$2a$10$.oT1iH2ky3igyGa2aS31/euCFlS7JLuJrwedUzGrShIy6ssn8pWfO', 'STUDENT', true, false),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a16', 'moderator@uniblog.com', 'moderator', '$2a$10$.oT1iH2ky3igyGa2aS31/euCFlS7JLuJrwedUzGrShIy6ssn8pWfO', 'MODERATOR', true, false);

-- Categories
INSERT INTO categories (id, name, slug, description) VALUES
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b01', 'Computer Science', 'computer-science', 'Programming, algorithms, and software engineering'),
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b02', 'Mathematics', 'mathematics', 'Pure and applied mathematics'),
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b03', 'Physics', 'physics', 'Quantum mechanics, astrophysics, and more'),
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b04', 'Literature', 'literature', 'Classic and contemporary literature analysis'),
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b05', 'Campus Life', 'campus-life', 'Student life, events, and community');

-- Tags
INSERT INTO tags (id, name, slug) VALUES
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c01', 'Java', 'java'),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c02', 'Spring Boot', 'spring-boot'),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c03', 'Python', 'python'),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c04', 'Algorithms', 'algorithms'),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c05', 'Machine Learning', 'machine-learning'),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c06', 'Calculus', 'calculus'),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c07', 'Tips', 'tips');

-- Posts
INSERT INTO posts (id, author_id, category_id, title, slug, content, status, views_count, published_at) VALUES
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d01', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b01', 'Getting Started with Spring Boot 3', 'getting-started-spring-boot-3',
 E'# Getting Started with Spring Boot 3\n\nSpring Boot 3 is the latest major release of the popular Java framework. In this post, we will cover the basics of setting up a new project.\n\n## Prerequisites\n\n- Java 17+\n- Maven or Gradle\n- An IDE (IntelliJ IDEA recommended)\n\n## Creating a Project\n\nUse Spring Initializr to bootstrap your project. Select the dependencies you need:\n\n```java\n@SpringBootApplication\npublic class DemoApplication {\n    public static void main(String[] args) {\n        SpringApplication.run(DemoApplication.class, args);\n    }\n}\n```\n\n## Key Features\n\n1. **Auto-configuration** - Spring Boot configures your application automatically\n2. **Starter dependencies** - Simplified dependency management\n3. **Embedded servers** - No need for external server deployment\n\nSpring Boot 3 also brings native compilation support via GraalVM, making your apps start faster and use less memory.', 'PUBLISHED', 245, NOW() - INTERVAL '5 days'),

('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d02', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b01', 'Understanding JVM Memory Model', 'understanding-jvm-memory-model',
 E'# Understanding JVM Memory Model\n\nThe Java Virtual Machine manages memory automatically, but understanding how it works is crucial for writing performant applications.\n\n## Heap Memory\n\nThe heap is divided into:\n- **Young Generation** - New objects are allocated here\n- **Old Generation** - Long-lived objects are promoted here\n- **Metaspace** - Class metadata\n\n## Garbage Collection\n\nModern JVMs use **G1GC** by default, which provides good throughput and low pause times.\n\n```bash\njava -XX:+UseG1GC -Xmx512m -jar app.jar\n```\n\nUnderstanding GC logs helps diagnose performance issues.', 'PUBLISHED', 189, NOW() - INTERVAL '3 days'),

('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d03', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13', 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b01', 'Python for Data Science: A Complete Guide', 'python-data-science-guide',
 E'# Python for Data Science\n\nPython has become the go-to language for data science. Here''s why and how to get started.\n\n## Essential Libraries\n\n- **NumPy** - Numerical computing\n- **Pandas** - Data manipulation\n- **Matplotlib** - Visualization\n- **Scikit-learn** - Machine Learning\n\n## Quick Example\n\n```python\nimport pandas as pd\nimport matplotlib.pyplot as plt\n\ndf = pd.read_csv("data.csv")\ndf.head()\n```\n\nThe ecosystem is vast and continuously growing.', 'PUBLISHED', 312, NOW() - INTERVAL '7 days'),

('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d04', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13', 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b02', 'Linear Algebra Essentials for University Students', 'linear-algebra-essentials',
 E'# Linear Algebra Essentials\n\nLinear algebra is foundational for many fields including computer science, physics, and engineering.\n\n## Vectors and Matrices\n\nA vector is an ordered list of numbers. A matrix is a rectangular array.\n\n$$A = \\begin{pmatrix} 1 & 2 \\\\ 3 & 4 \\end{pmatrix}$$\n\n## Key Concepts\n\n1. Matrix multiplication\n2. Determinants\n3. Eigenvalues and eigenvectors\n4. Linear transformations\n\nThese concepts are essential for machine learning and computer graphics.', 'PUBLISHED', 156, NOW() - INTERVAL '2 days'),

('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d05', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b05', 'Top 10 Study Tips for Finals', 'top-10-study-tips-finals',
 E'# Top 10 Study Tips for Finals\n\nFinals are approaching! Here are my tried-and-tested strategies:\n\n1. **Start early** - Don''t cram everything the night before\n2. **Use active recall** - Test yourself instead of re-reading\n3. **Spaced repetition** - Review material at increasing intervals\n4. **Teach someone** - Explaining concepts solidifies understanding\n5. **Take breaks** - Use the Pomodoro technique (25 min work, 5 min break)\n6. **Sleep well** - Your brain consolidates memories during sleep\n7. **Stay hydrated** - Dehydration impairs cognitive function\n8. **Exercise** - Even a short walk boosts brain activity\n9. **Limit distractions** - Put your phone away\n10. **Practice problems** - Do past exams and exercises\n\nGood luck everyone! You got this!', 'PUBLISHED', 478, NOW() - INTERVAL '1 day'),

('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d06', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b05', 'Best Coffee Spots Near Campus', 'best-coffee-spots-near-campus',
 E'# Best Coffee Spots Near Campus\n\nLet''s be real — you can''t survive college without good coffee. Here are the top spots:\n\n## 1. The Study Brew\nOpen 24/7, perfect for late-night study sessions. Try their caramel latte.\n\n## 2. Bean & Books\nA cozy spot with a great book collection. Their cold brew is amazing.\n\n## 3. Campus Grounds\nLocated right in the student center. Quick, affordable, and reliable.\n\n## 4. The Artisan\nFor when you need something fancy. Their pour-over is world-class.\n\n## 5. Midnight Mocha\nThe name says it all. Open until 2 AM with free Wi-Fi.\n\nWhat''s your go-to spot?', 'PUBLISHED', 523, NOW() - INTERVAL '12 hours');

-- Post Tags
INSERT INTO post_tags (post_id, tag_id) VALUES
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d01', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c01'),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d01', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c02'),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d02', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c01'),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d03', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c03'),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d03', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c05'),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d04', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c06'),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d05', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c07');

-- Comments
INSERT INTO comments (id, post_id, author_id, parent_id, body, is_deleted) VALUES
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380e01', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d01', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', NULL, 'Great introduction! Helped me understand the basics quickly.', false),
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380e02', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d01', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'e0eebc99-9c0b-4ef8-bb6d-6bb9bd380e01', 'Thanks Alice! Glad you found it helpful. Let me know if you have questions.', false),
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380e03', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d01', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', NULL, 'Could you add a section about Spring Security? That would be really useful.', false),
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380e04', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d05', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', NULL, 'These tips saved my semester! The Pomodoro technique is a game changer.', false),
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380e05', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d06', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', NULL, 'Midnight Mocha is definitely the best! Their mocha frappe is incredible.', false);

-- Likes
INSERT INTO likes (user_id, post_id) VALUES
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d01'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d01'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d05'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d05'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d05'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d06'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d06'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a16', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d03'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d03');

-- Subscriptions
INSERT INTO subscriptions (follower_id, author_id) VALUES
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12'),
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13');
