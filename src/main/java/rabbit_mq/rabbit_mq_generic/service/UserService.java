package rabbit_mq.rabbit_mq_generic.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import rabbit_mq.rabbit_mq_generic.entity.UserCredential;
import rabbit_mq.rabbit_mq_generic.producer.GenericMessageProducer;
import rabbit_mq.rabbit_mq_generic.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final GenericMessageProducer messageProducer;

    public UserService(UserRepository userRepository, GenericMessageProducer messageProducer) {
        this.userRepository = userRepository;
        this.messageProducer = messageProducer;
    }

    @Transactional
    public UserCredential createUser(UserCredential user) {
        // Save to DB (in transaction)
        UserCredential savedUser = userRepository.save(user);

        // Only send message if transaction commits
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            System.out.println("✅ Transaction committed. Sending message...");
                            messageProducer.send(savedUser);
                        }

                        @Override
                        public void afterCompletion(int status) {
                            if (status == TransactionSynchronization.STATUS_ROLLED_BACK) {
                                System.err.println("❌ Transaction rolled back. Message NOT sent.");
                            }
                        }
                    }
            );
        } else {
            // Fallback (no transaction)
            messageProducer.send(savedUser);
        }

        return savedUser;
    }
}
