package Security_Learn.SecurityLearn.Service;

import Security_Learn.SecurityLearn.Entity.user;
import Security_Learn.SecurityLearn.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public user CreateUser(user user){
      return userRepository.save(user);
    };

    public List<user> getAllUsers() {
        return userRepository.findAll();
    }
}
