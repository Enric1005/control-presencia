package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.EmployeeRequest;

import java.util.Optional;

public interface EmployeeRequestDeserializer {
    Optional<EmployeeRequest> deserialize(String body);
}
