package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.*;


public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitableUnits = new ArrayList<>();

        for (List<Unit> row : unitsByRow) {
            for (int i = 0; i < row.size(); i++) {
                Unit currentUnit = row.get(i);

                if (currentUnit == null || !currentUnit.isAlive()) {
                    continue; // Пропускаем пустые или мертвые клетки
                }

                boolean isBlocked;
                if (isLeftArmyTarget) {
                    // Для левой армии: блокирован, если слева есть живой юнит
                    isBlocked = (i > 0) && (row.get(i - 1) != null) && row.get(i - 1).isAlive();
                } else {
                    // Для правой армии: блокирован, если справа есть живой юнит
                    isBlocked = (i < row.size() - 1) && (row.get(i + 1) != null) && row.get(i + 1).isAlive();
                }

                if (!isBlocked) {
                    suitableUnits.add(currentUnit);
                }
            }
        }
        return suitableUnits;
    }
}
