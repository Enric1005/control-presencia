package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.model.Punch;

import java.util.List;
import java.util.Optional;

public record EffectivePunches(List<Punch> punches) {

    public EffectivePunches{
        punches = List.copyOf(punches);
    }

    private boolean isReplaced(Punch punch){
        return punches.stream().anyMatch(other -> other.replacesId().equals(Optional.of(punch.id())));
    }

    public List<Punch> list(){
        return punches.stream().filter(punch -> !isReplaced(punch)).toList();
    }
}
