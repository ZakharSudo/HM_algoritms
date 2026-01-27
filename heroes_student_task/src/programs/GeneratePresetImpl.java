package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        // 1. Сортируем юнитов по эффективности атаки (урон/стоимость)
        List<Unit> sortedByAttackEfficiency = new ArrayList<>(unitList);
        sortedByAttackEfficiency.sort((u1, u2) -> {
            double eff1 = (double) u1.getBaseAttack() / u1.getCost();
            double eff2 = (double) u2.getBaseAttack() / u2.getCost();
            return Double.compare(eff2, eff1); // Сортируем по убыванию
        });

        // 2. Сортируем юнитов по эффективности здоровья (здоровье/стоимость)
        List<Unit> sortedByHealthEfficiency = new ArrayList<>(unitList);
        sortedByHealthEfficiency.sort((u1, u2) -> {
            double eff1 = (double) u1.getHealth() / u1.getCost();
            double eff2 = (double) u2.getHealth() / u2.getCost();
            return Double.compare(eff2, eff1); // Сортируем по убыванию
        });

        Army army = new Army();
        List<Unit> armyUnits = new ArrayList<>();
        int totalPoints = 0;

        // 3. Счетчик для каждого типа юнитов (максимум 11 каждого типа)
        Map<String, Integer> unitCount = new HashMap<>();
        for (Unit unit : unitList) {
            unitCount.put(unit.getUnitType(), 0);
        }

        // 4. Этап 1: набираем самых эффективных по урону юнитов
        for (Unit unit : sortedByAttackEfficiency) {
            int maxCount = Math.min(11, (maxPoints - totalPoints) / unit.getCost());

            while (unitCount.get(unit.getUnitType()) < maxCount &&
                    totalPoints + unit.getCost() <= maxPoints) {

                Unit newUnit = createUnitCopy(unit, armyUnits.size());
                armyUnits.add(newUnit);
                totalPoints += unit.getCost();
                unitCount.put(unit.getUnitType(), unitCount.get(unit.getUnitType()) + 1);
            }
        }

        // 5. Этап 2: если остались очки, добираем самых живучих юнитов
        if (totalPoints < maxPoints) {
            for (Unit unit : sortedByHealthEfficiency) {
                if (unitCount.get(unit.getUnitType()) >= 11) {
                    continue; // Пропускаем, если уже достигли лимита
                }

                while (unitCount.get(unit.getUnitType()) < 11 &&
                        totalPoints + unit.getCost() <= maxPoints) {

                    Unit newUnit = createUnitCopy(unit, armyUnits.size());
                    armyUnits.add(newUnit);
                    totalPoints += unit.getCost();
                    unitCount.put(unit.getUnitType(), unitCount.get(unit.getUnitType()) + 1);
                }
            }
        }

        army.setUnits(armyUnits);
        army.setPoints(totalPoints);
        return army;
    }

    private Unit createUnitCopy(Unit original, int index) {
        // Создаем копию юнита с теми же характеристиками
        // Используем правильные названия полей из декомпилированного кода

        Unit copy = new Unit(
                original.getUnitType() + "_" + index,    // name
                original.getUnitType(),                  // unitType
                original.getHealth(),                    // health
                original.getBaseAttack(),                // baseAttack
                original.getCost(),                      // cost
                original.getAttackType(),                // attackType
                original.getAttackBonuses(),             // attackBonuses (не attackCharacteristics!)
                original.getDefenceBonuses(),            // defenceBonuses (не defenseCharacteristics!)
                0,                                       // xCoordinate
                0                                        // yCoordinate
        );

        copy.setAlive(true);
        return copy;
    }
}