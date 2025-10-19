package com.medistore.medistore.service;

import com.medistore.medistore.model.User;
import com.medistore.medistore.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    private final UserRepository repo;
    public UserService(UserRepository repo){ this.repo = repo; }
    public List<User> getAll(){ return repo.findAll(); }
    public User get(Long id){ return repo.findById(id).orElse(null); }
    public User create(User u){ return repo.save(u); }
    public User update(Long id, User u){ u.setId(id); return repo.save(u); }
    public void delete(Long id){ repo.deleteById(id); }
}
