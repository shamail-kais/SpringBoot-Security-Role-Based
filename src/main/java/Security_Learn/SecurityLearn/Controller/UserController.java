package Security_Learn.SecurityLearn.Controller;

import Security_Learn.SecurityLearn.Entity.user;
import Security_Learn.SecurityLearn.Repository.UserRepository;
import Security_Learn.SecurityLearn.Service.UserService;
import Security_Learn.SecurityLearn.Utility.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;

    @Autowired
    private JWTUtil jwtUtil;

    @GetMapping("/api/admin/allusers")
    public List<user> allUers(){
        return userService.getAllUsers();
    }

    @GetMapping("/api/user/hello")
    public String helloAdmin(){
        return "hello user";
    }

    @GetMapping("/api/admin/hello")
    public String helloUser(){
        return "hello admin";
    }

    @PostMapping("/api/auth/register")
    public ResponseEntity<?> registerUser(@RequestBody Map<String,String>body){
        String username = body.get("username");
        String email = body.get("email");
        String password = body.get("password");

        if (userRepository.findByEmail(email).isPresent()){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists");
        }
        String encodedPassword = passwordEncoder.encode(password);

        user user = new user();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setRole("ROLE_USER");  // force role USER

        userService.CreateUser(user);

        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String,String>body) {
        String email = body.get("email");
        String password = body.get("password");

        Optional<user> userExist = userRepository.findByEmail(email);
        if (userExist.isEmpty()){
            return new ResponseEntity<>("User Not registered", HttpStatus.UNAUTHORIZED);
        }
        user exixtingUser = userExist.get();

        if (!passwordEncoder.matches(password,exixtingUser.getPassword())){
            return new ResponseEntity<>("Invalid password", HttpStatus.UNAUTHORIZED);
        }
        // ✅ CREATE TOKEN
        String token = jwtUtil.generateToken(
                exixtingUser.getEmail(),
                exixtingUser.getRole()
        );

         return ResponseEntity.ok(Map.of(
                "email", email,
                "token", token
        ));
    }
}
