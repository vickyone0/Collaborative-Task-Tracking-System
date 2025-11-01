package com.example.Collaborative_Task_Tracking_System.service;

import com.example.Collaborative_Task_Tracking_System.model.Team;
import com.example.Collaborative_Task_Tracking_System.model.User;
import com.example.Collaborative_Task_Tracking_System.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TeamService {
    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    public Team createTeam(String name, String description) {
        User owner = authService.getCurrentUser();
        Team team = new Team(name, owner);
        team.setDescription(description);
        return teamRepository.save(team);
    }

    public Team joinTeam(Long teamId) {
        User user = authService.getCurrentUser();
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (team.getMembers().contains(user)) {
            throw new RuntimeException("You are already a member of this team");
        }

        team.getMembers().add(user);
        return teamRepository.save(team);
    }

    public List<Team> getMyTeams() {
        User currentUser = authService.getCurrentUser();
        return teamRepository.findTeamsByMemberId(currentUser.getId());
    }

    public Team getTeamById(Long teamId) {
        User currentUser = authService.getCurrentUser();
        Team team = teamRepository.findByIdAndMembersContaining(teamId, currentUser)
                .orElseThrow(() -> new RuntimeException("Team not found or you are not a member"));
        return team;
    }

    public void addMemberToTeam(Long teamId, Long userId) {
        User currentUser = authService.getCurrentUser();
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only team owner can add members");
        }

        User newMember = userService.getUserById(userId);
        if (team.getMembers().contains(newMember)) {
            throw new RuntimeException("User is already a member of this team");
        }

        team.getMembers().add(newMember);
        teamRepository.save(team);
    }

    public void removeMemberFromTeam(Long teamId, Long userId) {
        User currentUser = authService.getCurrentUser();
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only team owner can remove members");
        }

        User member = userService.getUserById(userId);
        if (member.getId().equals(team.getOwner().getId())) {
            throw new RuntimeException("Cannot remove team owner");
        }

        team.getMembers().remove(member);
        teamRepository.save(team);
    }
}

