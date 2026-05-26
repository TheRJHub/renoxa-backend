package com.renoxa.config;

import com.renoxa.model.ChatRoom;
import com.renoxa.model.User;
import com.renoxa.repository.ChatRoomRepository;
import com.renoxa.repository.UserRepository;
import com.renoxa.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final ChatService chatService;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // 1. Create Dummy User RJ if not exists
            if (!userRepository.existsByUsername("RJ")) {
                User rj = User.builder()
                        .username("RJ")
                        .fullName("RJ (The Creator)")
                        .email("rj@therjhub.com")
                        .password(passwordEncoder.encode("rj123"))
                        .platformId("Renoxa-TheRjHub-100000")
                        .status(User.UserStatus.ONLINE)
                        .bio("Creator of Renoxa. Not a bot, just a busy human.")
                        .statusMessage("Building the future of chat.")
                        .avatarUrl("https://api.dicebear.com/7.x/bottts/svg?seed=RJ")
                        .build();
                userRepository.save(rj);
                System.out.println("✅ Dummy User 'RJ' created successfully.");

                // 2. Create Global Welcome Room if not exists
                if (!chatRoomRepository.existsByNameAndType("Renoxa Global", ChatRoom.RoomType.GROUP)) {
                    ChatRoom globalRoom = chatService.createRoom(
                        "Renoxa Global", 
                        "Welcome to the official Renoxa Chat community!", 
                        ChatRoom.RoomType.GROUP, 
                        Arrays.asList(rj.getId()), 
                        rj.getId()
                    );
                    
                    // 3. Send Predefined Greet Messages
                    String greet = getRJGreeting();
                    chatService.sendMessage(greet, globalRoom.getId(), rj.getId(), com.renoxa.model.Message.MessageType.CHAT);
                    chatService.sendMessage("Just so you know: I'm a real person, not a bot! I might not reply instantly, but I'm always watching. 😉", 
                        globalRoom.getId(), rj.getId(), com.renoxa.model.Message.MessageType.CHAT);
                    
                    System.out.println("✅ Global Room and Welcome Messages from RJ initialized.");
                }
            }
        };
    }

    private String getRJGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        String timeGreet;
        if (hour >= 5 && hour < 12) timeGreet = "Good Morning! ☀️";
        else if (hour >= 12 && hour < 17) timeGreet = "Good Afternoon! 🌤️";
        else if (hour >= 17 && hour < 21) timeGreet = "Good Evening! 🌆";
        else timeGreet = "Good Night! 🌙";

        return timeGreet + " Welcome to Renoxa! I'm RJ, and this is our community space.";
    }
}
