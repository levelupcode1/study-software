package com.example.repository.service

import com.example.repository.entity.*
import com.example.repository.embeddable.Address
import com.example.repository.enums.UserStatus
import com.example.repository.repository.*
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DataInitializationService(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
    private val categoryRepository: CategoryRepository,
    private val userProfileRepository: UserProfileRepository
) {
    
    @PostConstruct
    @Transactional
    fun initializeData() {
        // 데이터가 이미 있는지 확인
        if (userRepository.count() > 0) {
            return
        }
        
        // 카테고리 생성
        val techCategory = Category(
            name = "기술",
            description = "프로그래밍과 기술 관련 게시글"
        )
        val lifeCategory = Category(
            name = "일상",
            description = "일상생활과 개인적인 이야기"
        )
        val travelCategory = Category(
            name = "여행",
            description = "여행 경험과 추천 장소"
        )
        
        val savedCategories = categoryRepository.saveAll(listOf(techCategory, lifeCategory, travelCategory))
        
        // 사용자 생성
        val user1 = User(
            name = "김철수",
            email = "kim@example.com",
            age = 30,
            status = UserStatus.ACTIVE
        )
        val user2 = User(
            name = "이영희",
            email = "lee@example.com",
            age = 25,
            status = UserStatus.ACTIVE
        )
        val user3 = User(
            name = "박민수",
            email = "park@example.com",
            age = 35,
            status = UserStatus.INACTIVE
        )
        
        val savedUsers = userRepository.saveAll(listOf(user1, user2, user3))
        
        // 사용자 프로필 생성
        val profile1 = UserProfile(
            user = savedUsers[0],
            address = Address(
                street = "강남대로 123",
                city = "서울",
                zipCode = "12345",
                country = "대한민국"
            ),
            phone = "010-1234-5678",
            bio = "안녕하세요! 개발자 김철수입니다."
        )
        
        val profile2 = UserProfile(
            user = savedUsers[1],
            phone = "010-9876-5432",
            bio = "디자이너 이영희입니다."
        )
        
        userProfileRepository.saveAll(listOf(profile1, profile2))
        
        // 게시글 생성
        val post1 = Post(
            title = "코틀린과 스프링 부트로 시작하는 웹 개발",
            content = "코틀린의 장점과 스프링 부트의 편리함에 대해 이야기해보겠습니다.",
            author = savedUsers[0]
        )
        post1.addCategory(savedCategories[0]) // 기술 카테고리
        
        val post2 = Post(
            title = "오늘의 일상",
            content = "좋은 하루를 보내고 있습니다. 날씨가 정말 좋네요!",
            author = savedUsers[1]
        )
        post2.addCategory(savedCategories[1]) // 일상 카테고리
        
        val post3 = Post(
            title = "제주도 여행 후기",
            content = "제주도의 아름다운 풍경과 맛있는 음식에 대해 소개합니다.",
            author = savedUsers[0]
        )
        post3.addCategory(savedCategories[2]) // 여행 카테고리
        
        val savedPosts = postRepository.saveAll(listOf(post1, post2, post3))
        
        // 댓글 생성
        val comment1 = Comment(
            content = "정말 유용한 정보네요! 감사합니다.",
            author = savedUsers[1],
            post = savedPosts[0]
        )
        
        val comment2 = Comment(
            content = "저도 코틀린을 배우고 싶어요!",
            author = savedUsers[2],
            post = savedPosts[0]
        )
        
        val comment3 = Comment(
            content = "제주도 정말 가고 싶어요!",
            author = savedUsers[1],
            post = savedPosts[2]
        )
        
        commentRepository.saveAll(listOf(comment1, comment2, comment3))
        
        println("초기 데이터가 성공적으로 생성되었습니다!")
        println("사용자 수: ${userRepository.count()}")
        println("게시글 수: ${postRepository.count()}")
        println("댓글 수: ${commentRepository.count()}")
        println("카테고리 수: ${categoryRepository.count()}")
    }
}
