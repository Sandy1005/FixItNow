# FixItNow: Hibernate to SQL Migration Guide

## Overview
This guide helps you migrate your FixItNow project from Hibernate/JPA to pure SQL using Spring's JdbcTemplate.

## Why Migrate from Hibernate to SQL?
1. **Performance**: Direct SQL queries can be more optimized
2. **Control**: Full control over database queries
3. **Simplicity**: Reduces ORM complexity
4. **Flexibility**: Easier to write custom queries

## Migration Steps

### 1. Update pom.xml

Remove or keep JPA dependency but add JDBC:

```xml
<!-- Keep Spring Boot JDBC Starter -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>

<!-- Optional: Keep this if you still need JPA for some entities -->
<!-- Comment out if removing completely -->
<!-- <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency> -->
```

### 2. Update Model Classes

Remove Hibernate annotations from entity classes:

**Before (Hibernate):**
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    @Email
    private String email;
}
```

**After (SQL):**
```java
public class User {
    private Long id;
    private String email;
    // No annotations needed - just plain POJOs
}
```

### 3. Update Repository Classes

Replace JPA repositories with SQL repositories:

**Before:**
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
```

**After:**
```java
@Repository
public class UserRepositorySQL {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, email);
            return Optional.of(user);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
```

### 4. Implement RowMapper

Create a RowMapper to map ResultSet to objects:

```java
private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
    User user = new User();
    user.setId(rs.getLong("id"));
    user.setName(rs.getString("name"));
    user.setEmail(rs.getString("email"));
    // Map all columns
    return user;
};
```

### 5. Update Services

Replace repository injection in services:

**Before:**
```java
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
}
```

**After:**
```java
@Service
public class UserService {
    @Autowired
    private UserRepositorySQL userRepository;
}
```

### 6. Database Setup

1. Run the schema.sql file to create tables:
   ```sql
   -- MySQL command
   source /path/to/schema.sql;
   ```

2. Or use Spring to initialize it automatically by placing it in:
   ```
   src/main/resources/sql/schema.sql
   ```

3. In application.properties:
   ```properties
   # Auto-initialize database schema
   spring.sql.init.mode=always
   spring.sql.init.data-locations=classpath:sql/schema.sql
   ```

### 7. Files Created for SQL Migration

The following SQL repositories have been created:
- `UserRepositorySQL.java` - User management
- `ServiceRepositorySQL.java` - Service management
- `BookingRepositorySQL.java` - Booking management

Additional repositories to create (follow the same pattern):
- `ReviewRepositorySQL.java`
- `ChatRoomRepositorySQL.java`
- `ChatMessageRepositorySQL.java`
- `DisputeRepositorySQL.java`
- `MessageRepositorySQL.java`
- `PasswordResetTokenRepositorySQL.java`

### 8. SQL Operations Reference

**SELECT:**
```java
String sql = "SELECT * FROM users WHERE email = ?";
User user = jdbcTemplate.queryForObject(sql, userRowMapper, email);
```

**INSERT:**
```java
String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
jdbcTemplate.update(sql, user.getName(), user.getEmail());
```

**UPDATE:**
```java
String sql = "UPDATE users SET name = ? WHERE id = ?";
jdbcTemplate.update(sql, newName, userId);
```

**DELETE:**
```java
String sql = "DELETE FROM users WHERE id = ?";
jdbcTemplate.update(sql, userId);
```

### 9. Transaction Management

Add @Transactional annotation for transaction handling:

```java
@Service
public class UserService {
    
    @Transactional
    public void saveUser(User user) {
        userRepository.save(user);
    }
}
```

### 10. Common Patterns

**Batch Operations:**
```java
String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
    @Override
    public void setValues(PreparedStatement ps, int i) {
        // Set parameters
    }
    
    @Override
    public int getBatchSize() {
        return list.size();
    }
});
```

**Named Parameters:**
```java
NamedParameterJdbcTemplate namedJdbcTemplate;
String sql = "SELECT * FROM users WHERE email = :email";
SqlParameterSource params = new MapSqlParameterSource("email", email);
User user = namedJdbcTemplate.queryForObject(sql, params, userRowMapper);
```

## Troubleshooting

### Issue: NullPointerException in RowMapper
**Solution**: Check that column names match exactly (case-sensitive)

### Issue: GeneratedKey not working
**Solution**: Use KeyHolder with GeneratedKeyHolder for auto-increment IDs

### Issue: No suitable driver found
**Solution**: Ensure MySQL driver is in pom.xml

## Next Steps

1. Update all service layer classes to use new SQL repositories
2. Test all database operations
3. Run the application and verify functionality
4. Remove old Hibernate/JPA annotations from entity classes
5. Remove spring-boot-starter-data-jpa from pom.xml (optional)

## Testing

Create unit tests for repositories:

```java
@DataJdbcTest
public class UserRepositorySQLTest {
    
    @Autowired
    private UserRepositorySQL userRepository;
    
    @Test
    public void testFindByEmail() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setName("Test User");
        
        User saved = userRepository.save(user);
        Optional<User> found = userRepository.findByEmail("test@example.com");
        
        assertTrue(found.isPresent());
        assertEquals("Test User", found.get().getName());
    }
}
```

## Performance Tips

1. Use indexes on frequently searched columns
2. Use batch operations for bulk inserts
3. Avoid N+1 query problems with proper joins
4. Cache frequently accessed data
5. Monitor query execution times

## References

- [Spring JdbcTemplate Documentation](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/jdbc/core/JdbcTemplate.html)
- [MySQL Documentation](https://dev.mysql.com/doc/)
- [Spring Data JDBC](https://spring.io/projects/spring-data-jdbc)
