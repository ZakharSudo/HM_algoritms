package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {

        List<Unit> sortedByAttackEfficiency = new ArrayList<>(unitList);
        sortedByAttackEfficiency.sort((u1, u2) -> {
            double eff1 = (double) u1.getBaseAttack() / u1.getCost();
            double eff2 = (double) u2.getBaseAttack() / u2.getCost();
            return Double.compare(eff2, eff1);
        });

        List<Unit> sortedByHealthEfficiency = new ArrayList<>(unitList);
        sortedByHealthEfficiency.sort((u1, u2) -> {
            double eff1 = (double) u1.getHealth() / u1.getCost();
            double eff2 = (double) u2.getHealth() / u2.getCost();
            return Double.compare(eff2, eff1);
        });

        Army army = new Army();
        List<Unit> armyUnits = new ArrayList<>();
        int totalPoints = 0;

        Map<String, Integer> unitCount = new HashMap<>();
        for (Unit unit : unitList) {
            unitCount.put(unit.getUnitType(), 0);
        }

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

        if (totalPoints < maxPoints) {
            for (Unit unit : sortedByHealthEfficiency) {
                if (unitCount.get(unit.getUnitType()) >= 11) {
                    continue;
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

        Unit copy = new Unit();
        copy.setName(original.getUnitType() + "_" + index);
        copy.setUnitType(original.getUnitType());
        copy.setHealth(original.getHealth());
        copy.setBaseAttack(original.getBaseAttack());
        copy.setCost(original.getCost());
        copy.setAttackType(original.getAttackType());
        copy.setAlive(true);
        return copy;
    }
}