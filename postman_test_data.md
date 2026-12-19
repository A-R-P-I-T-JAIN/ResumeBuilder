# Postman API Testing Reference & Dummy Data

This file contains mock payloads and endpoint structures for all API endpoints across the **Auth Service** (Port `8081`) and **Profile Service** (Port `8082`).

---

## 1. Authentication Service (Port 8081)

### Sign Up
* **POST** `http://localhost:8081/api/auth/v1/signup`
* **Body (JSON):**
```json
{
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "password": "SecurePassword123!"
}
```

### Log In
* **POST** `http://localhost:8081/api/auth/v1/login`
* **Body (JSON):**
```json
{
  "email": "jane.doe@example.com",
  "password": "SecurePassword123!"
}
```
* *Note: Copy the `accessToken` from this response and add it as a `Bearer Token` in the Authorization tab in Postman for all Profile Service requests.*

### Get Authenticated User Details
* **GET** `http://localhost:8081/api/auth/v1/me`
* **Headers:** `Authorization: Bearer <token>`

---

## 2. Profile & Education (Port 8082)

### Create My Profile (Initialize)
* **POST** `http://localhost:8082/api/profile/v1/me`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON - Optional):**
```json
{
  "displayName": "Jane Doe",
  "headline": "Junior Java Developer"
}
```

### Get My Profile
* **GET** `http://localhost:8082/api/profile/v1/me`
* **Headers:** `Authorization: Bearer <token>`

### Update My Profile
* **PATCH** `http://localhost:8082/api/profile/v1/me`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "displayName": "Jane Doe",
  "headline": "Senior Java Developer | Spring Boot Expert",
  "phone": "+1-555-0199",
  "city": "Austin",
  "state": "Texas",
  "country": "United States",
  "linkedinUrl": "https://linkedin.com/in/janedoe",
  "githubUrl": "https://github.com/janedoe",
  "portfolioUrl": "https://janedoe.dev",
  "leetcodeUrl": "https://leetcode.com/janedoe",
  "summary": "Experienced software engineer specializing in scalable backend microservices, clean code principles, and cloud architectures.",
  "onboardingCompleted": true
}
```

### List My Education
* **GET** `http://localhost:8082/api/profile/v1/education`
* **Headers:** `Authorization: Bearer <token>`

### Create Education
* **POST** `http://localhost:8082/api/profile/v1/education`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "institution": "University of Texas at Austin",
  "degree": "Bachelor of Science",
  "specialization": "Computer Science",
  "cgpa": 3.85,
  "startDate": "2018-09-01",
  "endDate": "2022-05-30",
  "currentlyStudying": false
}
```

### Update Education
* **PATCH** `http://localhost:8082/api/profile/v1/education/{educationId}`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "cgpa": 3.90
}
```

### Delete Education
* **DELETE** `http://localhost:8082/api/profile/v1/education/{educationId}`
* **Headers:** `Authorization: Bearer <token>`

---

## 3. Skills Module (Port 8082)

### Get Active Categories
* **GET** `http://localhost:8082/api/profile/v1/skill-categories`
* **Headers:** `Authorization: Bearer <token>`

### Search Master Skills
* **GET** `http://localhost:8082/api/profile/v1/skills?search=Spr&size=5`
* **Headers:** `Authorization: Bearer <token>`

### Get Master Skill Details
* **GET** `http://localhost:8082/api/profile/v1/skills/{skillId}`
* **Headers:** `Authorization: Bearer <token>`

### Get My Skills (Grouped by Category)
* **GET** `http://localhost:8082/api/profile/v1/my-skills`
* **Headers:** `Authorization: Bearer <token>`

### Attach Skill to My Profile
* **POST** `http://localhost:8082/api/profile/v1/my-skills`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "skillId": "<skill_uuid_from_search>",
  "isPinned": true
}
```

### Toggle Pin on User Skill
* **PATCH** `http://localhost:8082/api/profile/v1/my-skills/{userSkillId}`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "isPinned": false
}
```

### Detach Skill from My Profile
* **DELETE** `http://localhost:8082/api/profile/v1/my-skills/{userSkillId}`
* **Headers:** `Authorization: Bearer <token>`

---

## 4. Projects Module (Port 8082)

### List All My Projects
* **GET** `http://localhost:8082/api/profile/v1/projects`
* **Headers:** `Authorization: Bearer <token>`

### Get Project Details (Includes Highlights & Skills)
* **GET** `http://localhost:8082/api/profile/v1/projects/{projectId}`
* **Headers:** `Authorization: Bearer <token>`

### Create Project Metadata
* **POST** `http://localhost:8082/api/profile/v1/projects`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "title": "Resume Builder Application",
  "overview": "A scalable platform built with Spring Boot microservices and React for real-time resume generation.",
  "githubUrl": "https://github.com/janedoe/resume-builder",
  "liveUrl": "https://resumebuilder-live.demo",
  "projectType": "PERSONAL",
  "status": "IN_PROGRESS",
  "isPinned": true,
  "startDate": "2025-06-01"
}
```

### Update Project Metadata
* **PATCH** `http://localhost:8082/api/profile/v1/projects/{projectId}`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "status": "COMPLETED",
  "endDate": "2026-07-10"
}
```

### Delete Project
* **DELETE** `http://localhost:8082/api/profile/v1/projects/{projectId}`
* **Headers:** `Authorization: Bearer <token>`

### List Project Highlights
* **GET** `http://localhost:8082/api/profile/v1/projects/{projectId}/highlights`
* **Headers:** `Authorization: Bearer <token>`

### Add Project Highlight
* **POST** `http://localhost:8082/api/profile/v1/projects/{projectId}/highlights`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "description": "Implemented JWT-based secure authorization flow using OAuth2 Resource Server.",
  "displayOrder": 1
}
```

### Update Project Highlight
* **PATCH** `http://localhost:8082/api/profile/v1/projects/highlights/{highlightId}`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "description": "Implemented HMAC-SHA256 JWT-based secure authorization flow using OAuth2 Resource Server."
}
```

### Delete Project Highlight
* **DELETE** `http://localhost:8082/api/profile/v1/projects/highlights/{highlightId}`
* **Headers:** `Authorization: Bearer <token>`

### List Project Skills
* **GET** `http://localhost:8082/api/profile/v1/projects/{projectId}/skills`
* **Headers:** `Authorization: Bearer <token>`

### Attach Skill to Project
* **POST** `http://localhost:8082/api/profile/v1/projects/{projectId}/skills`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "skillId": "<skill_uuid_from_search>"
}
```

### Detach Skill from Project
* **DELETE** `http://localhost:8082/api/profile/v1/projects/{projectId}/skills/{skillId}`
* **Headers:** `Authorization: Bearer <token>`

---

## 5. Experience Module (Port 8082)

### List My Experiences
* **GET** `http://localhost:8082/api/profile/v1/experience`
* **Headers:** `Authorization: Bearer <token>`

### Get Experience Details (Includes Highlights & Skills)
* **GET** `http://localhost:8082/api/profile/v1/experience/{experienceId}`
* **Headers:** `Authorization: Bearer <token>`

### Create Experience Metadata
* **POST** `http://localhost:8082/api/profile/v1/experience`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "company": "Tech Innovations Inc.",
  "role": "Software Engineer II",
  "employmentType": "FULL_TIME",
  "location": "Dallas, TX",
  "companyWebsite": "https://techinnovations.demo",
  "overview": "Responsible for designing and maintaining core banking microservices APIs.",
  "currentlyWorking": true,
  "isPinned": true,
  "startDate": "2024-02-01"
}
```

### Update Experience Metadata
* **PATCH** `http://localhost:8082/api/profile/v1/experience/{experienceId}`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "currentlyWorking": false,
  "endDate": "2026-07-12"
}
```

### Delete Experience
* **DELETE** `http://localhost:8082/api/profile/v1/experience/{experienceId}`
* **Headers:** `Authorization: Bearer <token>`

### List Experience Highlights
* **GET** `http://localhost:8082/api/profile/v1/experience/{experienceId}/highlights`
* **Headers:** `Authorization: Bearer <token>`

### Add Experience Highlight
* **POST** `http://localhost:8082/api/profile/v1/experience/{experienceId}/highlights`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "description": "Re-architected core messaging pipelines reducing processing latency by 20%.",
  "displayOrder": 1
}
```

### Update Experience Highlight
* **PATCH** `http://localhost:8082/api/profile/v1/experience/highlights/{highlightId}`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "description": "Re-architected Kafka messaging pipelines reducing end-to-end latency by 20%."
}
```

### Delete Experience Highlight
* **DELETE** `http://localhost:8082/api/profile/v1/experience/highlights/{highlightId}`
* **Headers:** `Authorization: Bearer <token>`

### List Experience Skills
* **GET** `http://localhost:8082/api/profile/v1/experience/{experienceId}/skills`
* **Headers:** `Authorization: Bearer <token>`

### Attach Skill to Experience
* **POST** `http://localhost:8082/api/profile/v1/experience/{experienceId}/skills`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "skillId": "<skill_uuid_from_search>"
}
```

### Detach Skill from Experience
* **DELETE** `http://localhost:8082/api/profile/v1/experience/{experienceId}/skills/{skillId}`
* **Headers:** `Authorization: Bearer <token>`

---

## 6. Achievements & Certifications (Port 8082)

### List My Achievements
* **GET** `http://localhost:8082/api/profile/v1/achievements`
* **Headers:** `Authorization: Bearer <token>`

### Get Achievement Details
* **GET** `http://localhost:8082/api/profile/v1/achievements/{achievementId}`
* **Headers:** `Authorization: Bearer <token>`

### Create Achievement
* **POST** `http://localhost:8082/api/profile/v1/achievements`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "title": "Outstanding Leadership Award",
  "description": "Recognized for leading a cross-functional team of 15 members to successfully launch the regional client dashboard ahead of schedule.",
  "issuer": "Tech Innovations Inc.",
  "type": "LEADERSHIP",
  "achievementDate": "2025-12-15",
  "credentialUrl": "https://example.com/awards/leadership-2025",
  "isPinned": true
}
```

### Update Achievement
* **PATCH** `http://localhost:8082/api/profile/v1/achievements/{achievementId}`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "description": "Recognized for leading a team of 15 members to deliver the regional client dashboard 2 weeks ahead of schedule."
}
```

### Delete Achievement
* **DELETE** `http://localhost:8082/api/profile/v1/achievements/{achievementId}`
* **Headers:** `Authorization: Bearer <token>`

### List My Certifications
* **GET** `http://localhost:8082/api/profile/v1/certifications`
* **Headers:** `Authorization: Bearer <token>`

### Get Certification Details
* **GET** `http://localhost:8082/api/profile/v1/certifications/{certificationId}`
* **Headers:** `Authorization: Bearer <token>`

### Create Certification (With Expiry)
* **POST** `http://localhost:8082/api/profile/v1/certifications`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "name": "AWS Certified Solutions Architect – Associate",
  "issuer": "Amazon Web Services",
  "credentialId": "AWS-ASA-9988",
  "credentialUrl": "https://aws.amazon.com/verify/aws-asa-9988",
  "verificationUrl": "https://aws.amazon.com/verify",
  "doesExpire": true,
  "issueDate": "2024-05-15",
  "expiryDate": "2027-05-15",
  "isPinned": true
}
```

### Create Certification (Without Expiry)
* **POST** `http://localhost:8082/api/profile/v1/certifications`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "name": "Oracle Certified Professional: Java SE 21 Developer",
  "issuer": "Oracle Corporation",
  "credentialId": "OCP-JAVA-21",
  "credentialUrl": "https://oracle.com/verify/ocp-java-21",
  "verificationUrl": "https://oracle.com/verify",
  "doesExpire": false,
  "issueDate": "2024-01-20",
  "isPinned": false
}
```

### Update Certification
* **PATCH** `http://localhost:8082/api/profile/v1/certifications/{certificationId}`
* **Headers:** `Authorization: Bearer <token>`
* **Body (JSON):**
```json
{
  "isPinned": true
}
```

### Delete Certification
* **DELETE** `http://localhost:8082/api/profile/v1/certifications/{certificationId}`
* **Headers:** `Authorization: Bearer <token>`
