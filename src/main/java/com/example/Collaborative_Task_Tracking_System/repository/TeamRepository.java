package com.example.Collaborative_Task_Tracking_System.repository;

import com.example.Collaborative_Task_Tracking_System.model.Team;
import com.example.Collaborative_Task_Tracking_System.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByOwner(User owner);
    
    @Query("SELECT t FROM Team t JOIN t.members m WHERE m.id = :userId")
    List<Team> findTeamsByMemberId(@Param("userId") Long userId);
    
    Optional<Team> findByIdAndMembersContaining(Long id, User user);
}

