package com.webtruyen.bespring.service.users;

import com.webtruyen.bespring.dto.auth.RegisterRequest;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.common.exception.NotFoundException;
import com.webtruyen.bespring.common.response.PageMeta;
import com.webtruyen.bespring.common.response.PageResult;
import com.webtruyen.bespring.common.util.QueryHelper;
import com.webtruyen.bespring.service.otps.OtpsService;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.shared.model.Book;
import com.webtruyen.bespring.shared.model.OtpToken;
import com.webtruyen.bespring.shared.model.User;
import com.webtruyen.bespring.repository.BookRepository;
import com.webtruyen.bespring.repository.UserRepository;
import com.webtruyen.bespring.dto.users.ChangePasswordRequest;
import com.webtruyen.bespring.dto.users.CreateUserRequest;
import com.webtruyen.bespring.dto.users.UpdateUserRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class UsersService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpsService otpsService;
    private final JavaMailSender mailSender;
    private final MongoTemplate mongoTemplate;

    public UsersService(UserRepository userRepository,
                        BookRepository bookRepository,
                        PasswordEncoder passwordEncoder,
                        OtpsService otpsService,
                        JavaMailSender mailSender,
                        MongoTemplate mongoTemplate) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpsService = otpsService;
        this.mailSender = mailSender;
        this.mongoTemplate = mongoTemplate;
    }

    public boolean isEmailExist(String email) {
        return userRepository.existsByEmail(email);
    }

    public Map<String, Object> create(CreateUserRequest request) {
        if (isEmailExist(request.getEmail())) {
            throw new BadRequestException("Email already exist");
        }

        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(request.getRole() == null ? "USER" : request.getRole())
            .coin(request.getCoin() == null ? 0 : request.getCoin())
            .avatar(request.getAvatar())
            .accountType(request.getAccountType() == null ? "LOCAL" : request.getAccountType())
            .isActive(request.getIsActive() != null && request.getIsActive())
            .refreshToken(request.getRefreshToken())
            .codeId(request.getCodeId())
            .books(request.getBooks() == null ? new ArrayList<>() : request.getBooks())
            .chapters(request.getChapters() == null ? new ArrayList<>() : request.getChapters())
            .likeBooks(new ArrayList<>())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        User saved = userRepository.save(user);
        return sanitize(saved);
    }

    public void addCoin(String userId, int coin) {
        User user = findUserById(userId);
        int currentCoin = user.getCoin() == null ? 0 : user.getCoin();
        user.setCoin(currentCoin + coin);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
    }

    public void updateUserName(String email, String name) {
        User user = findByEmail(email);
        user.setName(name);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
    }

    public PageResult<Map<String, Object>> findAll(Map<String, String> queryParams) {
        int current = QueryHelper.current(queryParams, 1);
        int pageSize = QueryHelper.pageSize(queryParams, 10);

        Query query = new Query();
        queryParams.forEach((k, v) -> {
            if (v == null || v.isBlank()) {
                return;
            }
            if (Set.of("current", "pageSize", "sort").contains(k)) {
                return;
            }
            query.addCriteria(Criteria.where(k).is(v));
        });

        long total = mongoTemplate.count(query, User.class);
        int pages = (int) Math.ceil(total / (double) pageSize);

        Sort sort = QueryHelper.parseSort(queryParams, Sort.by(Sort.Direction.DESC, "createdAt"));
        query.with(sort)
            .skip((long) (current - 1) * pageSize)
            .limit(pageSize);

        List<Map<String, Object>> users = mongoTemplate.find(query, User.class)
            .stream()
            .map(this::sanitize)
            .toList();

        return new PageResult<>(new PageMeta(current, pageSize, pages, total), users);
    }

    public Map<String, Object> findOne(String id) {
        return sanitize(findUserById(id));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public Optional<User> findByEmailOptional(String email) {
        return userRepository.findByEmail(email);
    }

    public User findByRefreshToken(String refreshToken) {
        return userRepository.findByRefreshToken(refreshToken)
            .orElseThrow(() -> new BadRequestException("User not found or invalid refresh token"));
    }

    public Map<String, Object> update(UpdateUserRequest request) {
        User user = findUserById(request.getId());
        if (request.getName() != null) user.setName(request.getName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getCoin() != null) user.setCoin(request.getCoin());
        if (request.getAvatar() != null) user.setAvatar(request.getAvatar());
        if (request.getBooks() != null) user.setBooks(request.getBooks());
        if (request.getChapters() != null) user.setChapters(request.getChapters());
        if (request.getRole() != null) user.setRole(request.getRole());
        user.setUpdatedAt(Instant.now());
        return sanitize(userRepository.save(user));
    }

    public Map<String, Object> remove(String id) {
        User user = findUserById(id);
        userRepository.delete(user);
        return Map.of("deleted", true, "id", id);
    }

    public Map<String, Object> handleRegister(RegisterRequest request) {
        if (isEmailExist(request.getEmail())) {
            throw new BadRequestException("Email already exist");
        }

        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .role("USER")
            .coin(0)
            .avatar("")
            .accountType("LOCAL")
            .isActive(true)
            .refreshToken(null)
            .codeId(UUID.randomUUID().toString())
            .codeExpiredAt(Instant.now().plus(1, ChronoUnit.MINUTES))
            .books(new ArrayList<>())
            .chapters(new ArrayList<>())
            .likeBooks(new ArrayList<>())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        User saved = userRepository.save(user);
        return Map.of("_id", saved.getId());
    }

    public void updateUserToken(String refreshToken, String id) {
        User user = findUserById(id);
        user.setRefreshToken(refreshToken);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
    }

    public void activeEmail(String id, String codeId) {
        User user = findUserById(id);
        if (user.getCodeExpiredAt() != null && user.getCodeExpiredAt().isBefore(Instant.now())) {
            throw new BadRequestException("Code expired");
        }

        if (user.getCodeId() == null || !user.getCodeId().equals(codeId)) {
            throw new BadRequestException("Invalid activation code");
        }

        user.setIsActive(true);
        user.setCodeId(null);
        user.setCodeExpiredAt(null);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
    }

    public void updateUserPassword(String email, String password) {
        User user = findByEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
    }

    public boolean forgotPassword(String token) {
        OtpToken otpToken = otpsService.checkToken(token);
        User user = findByEmail(otpToken.getEmail());
        String newPassword = UUID.randomUUID().toString();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
        otpsService.remove(token);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Mật khẩu mới của bạn");
        message.setText("Mật khẩu mới của bạn là: " + newPassword);
        mailSender.send(message);

        return true;
    }

    public Map<String, String> changePassword(CurrentUser currentUser, ChangePasswordRequest request) {
        User user = findUserById(currentUser.id());
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
        return Map.of("message", "Change password successfully");
    }

    public Map<String, Object> unfollowBook(String userId, String bookId) {
        User user = findUserById(userId);
        user.getBooks().remove(bookId);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        bookRepository.findById(bookId).ifPresent(book -> {
            book.getUsers().remove(userId);
            book.setUpdatedAt(Instant.now());
            bookRepository.save(book);
        });

        return sanitize(findUserById(userId));
    }

    public Map<String, Object> followBook(String userId, String bookId) {
        User user = findUserById(userId);
        if (!user.getBooks().contains(bookId)) {
            user.getBooks().add(bookId);
        }
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        Book book = bookRepository.findById(bookId).orElseThrow(() -> new NotFoundException("Book not found"));
        if (!book.getUsers().contains(userId)) {
            book.getUsers().add(userId);
        }
        book.setUpdatedAt(Instant.now());
        bookRepository.save(book);

        return sanitize(findUserById(userId));
    }

    private User findUserById(String id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private Map<String, Object> sanitize(User user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("_id", user.getId());
        result.put("name", user.getName());
        result.put("email", user.getEmail());
        result.put("role", user.getRole());
        result.put("coin", user.getCoin());
        result.put("avatar", user.getAvatar());
        result.put("accountType", user.getAccountType());
        result.put("isActive", user.getIsActive());
        result.put("books", user.getBooks());
        result.put("chapters", user.getChapters());
        result.put("likeBooks", user.getLikeBooks());
        result.put("createdAt", user.getCreatedAt());
        result.put("updatedAt", user.getUpdatedAt());
        return result;
    }
}
