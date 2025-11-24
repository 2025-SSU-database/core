# 기능 구현 설명서

이 문서는 Redis 연결, 이메일 초대, 코드 검증 및 초대 수락 기능의 구현 방법에 대해 설명합니다.

## 1. Redis 연결 및 설정

Redis는 인메모리 데이터 저장소로, 이 프로젝트에서는 주로 이메일 초대 코드와 같은 임시 데이터를 저장하는 데 사용됩니다. Redis와의 연결 및 설정은 `RedisConfig.java` 파일에서 관리합니다.

### 주요 구현 내용 (`RedisConfig.java`)

- **`@Configuration`**: 이 클래스가 Spring의 설정 파일임을 나타냅니다.
- **`RedisTemplate<String, Object>` Bean 등록**:
    - Redis 서버와의 상호작용을 위한 `RedisTemplate`을 Spring Bean으로 등록합니다.
    - **Key Serializer**: Redis에 저장될 데이터의 키(Key)를 `StringRedisSerializer`를 사용하여 문자열 형식으로 직렬화합니다.
    - **Value Serializer**: 값(Value)은 `GenericJackson2JsonRedisSerializer`를 사용하여 JSON 형식으로 직렬화합니다. 이를 통해 복잡한 Java 객체(`InvitationData`)도 유연하게 저장하고 읽어올 수 있습니다.

```java
// com.ssu_database.core.config.RedisConfig.java

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Key는 String으로 직렬화
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // Value는 JSON으로 직렬화
        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(serializer);
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();
        return template;
    }
}
```

## 2. 이메일 초대 기능

워크스페이스 관리자가 다른 사용자를 이메일로 초대하는 기능입니다. 이 과정은 `InvitationService`에서 시작되어 `EmailService`를 통해 실제 이메일을 발송합니다.

### 주요 구현 내용

#### 가. 초대 생성 (`InvitationService.java`)

1.  **초대자 및 워크스페이스 검증**: 초대를 보내는 사용자와 대상 워크스페이스가 유효한지 데이터베이스에서 확인합니다.
2.  **권한 검증**: 초대자가 `ADMIN` 또는 `OWNER` 권한을 가졌는지 확인하여 무단 초대를 방지합니다.
3.  **초대 코드 생성**: `UUID.randomUUID()`를 사용하여 고유한 초대 코드를 생성합니다.
4.  **Redis에 초대 정보 저장**:
    - `InvitationData` DTO(초대받는 사람 이메일, 워크스페이스 ID, 초대한 사람 ID)를 생성합니다.
    - 생성된 초대 코드를 Key로, `InvitationData`를 Value로 하여 Redis에 저장합니다.
    - `opsForValue().set()` 메서드를 사용하여 **24시간의 유효기간(TTL)**을 설정합니다. 24시간이 지나면 해당 데이터는 Redis에서 자동으로 삭제됩니다.
5.  **비동기 이메일 전송**: `EmailService`의 `sendInviteEmail` 메서드를 호출하여 이메일 전송을 요청합니다.

#### 나. 이메일 전송 (`EmailServiceImpl.java`)

- **`@Async`**: 이메일 전송은 시간이 걸릴 수 있는 작업이므로, `@Async` 어노테이션을 사용하여 **비동기**로 처리합니다. 이를 통해 이메일 전송 중에도 다른 요청을 계속 처리할 수 있어 시스템 응답성이 향상됩니다.
- **`JavaMailSender`**: Spring Mail 라이브러리의 `JavaMailSender`를 사용하여 이메일을 구성하고 발송합니다.
- **이메일 내용**: 초대 링크와 초대 코드가 포함된 본문을 생성하여 사용자에게 전송합니다.

```java
// com.ssu_database.core.service.EmailServiceImpl.java

@Async
@Override
public void sendInviteEmail(String email, String inviteCode, String workspaceName) {
    try {
        SimpleMailMessage message = new SimpleMailMessage();
        // ... (메시지 설정)
        mailSender.send(message);
    } catch (Exception e) {
        // ... (에러 처리)
    }
}
```

## 3. 초대 코드 검증 및 수락

사용자가 이메일의 초대 링크를 클릭하거나 코드를 직접 입력했을 때, 해당 초대의 유효성을 검증하고 수락 처리합니다.

### 주요 구현 내용 (`InvitationService.java`)

#### 가. 코드 검증 (`verifyCode`)

1.  **Redis 조회**: 전달받은 초대 코드를 Key로 사용하여 Redis에서 `InvitationData`를 조회합니다.
2.  **유효성 확인**:
    - Redis에 해당 Key가 존재하지 않으면, 유효 기간이 만료되었거나 잘못된 코드이므로 예외를 발생시킵니다.
    - Key가 존재하면, 저장된 `InvitationData`를 반환하여 어떤 워크스페이스로의 초대인지 알려줍니다.
3.  **사용자 존재 여부 확인**: 초대받은 이메일을 가진 사용자가 이미 회원인지 확인하여 프론트엔드에서 회원가입 또는 로그인 플로우를 결정할 수 있도록 정보를 함께 반환합니다.

#### 나. 초대 수락 (`acceptInvitation`)

1.  **코드 재검증**: `verifyCode` 로직과 유사하게 Redis를 통해 초대 정보의 유효성을 다시 한번 확인합니다.
2.  **중복 멤버 확인**: 초대받은 사용자가 이미 해당 워크스페이스의 멤버인지 확인하고, 중복된 경우 예외를 발생시킵니다.
3.  **워크스페이스 멤버 추가**:
    - `WorkspaceMember` 엔티티를 새로 생성합니다.
    - 역할(Role)은 기본값인 `MEMBER`로 설정합니다.
    - 데이터베이스의 `workspace_members` 테이블에 해당 정보를 저장합니다.
4.  **Redis 데이터 삭제**:
    - 초대가 성공적으로 수락되었으므로, 재사용을 방지하기 위해 Redis에 저장된 초대 정보를 즉시 삭제합니다.
    - `redisTemplate.delete(redisKey)`를 호출하여 데이터를 제거합니다.

이러한 흐름을 통해 사용자는 안전하고 효율적으로 워크스페이스에 초대될 수 있습니다.

