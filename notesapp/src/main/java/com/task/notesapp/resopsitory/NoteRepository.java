package com.task.notesapp.resopsitory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.task.notesapp.entity.Notes;
import com.task.notesapp.entity.User;


@Repository
public interface NoteRepository extends JpaRepository<Notes, Long> {

	List<Notes> findByUser(User currentUser);

}
