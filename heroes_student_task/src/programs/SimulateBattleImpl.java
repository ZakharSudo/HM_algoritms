package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;
    private int simSpeed = 100; // скорость симуляции в миллисекундах

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> allUnits = new ArrayList<>();
        allUnits.addAll(playerArmy.getUnits());
        allUnits.addAll(computerArmy.getUnits());

        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {

            List<Unit> aliveUnits = new ArrayList<>();
            for (Unit unit : allUnits) {
                if (unit.isAlive()) {
                    aliveUnits.add(unit);
                }
            }

            aliveUnits.sort((u1, u2) -> Integer.compare(u2.getBaseAttack(), u1.getBaseAttack()));

            for (Unit unit : new ArrayList<>(aliveUnits)) {

                if (!unit.isAlive()) {
                    continue;
                }

                Unit target = unit.getProgram().attack();

                if (target != null) {

                    printBattleLog.printBattleLog(unit, target);

                    System.out.println("Здоровье " + target.getName() + ": " +
                            target.getHealth() + "/" + getMaxHealth(target));

                    printHealthBar(target);

                    Thread.sleep(simSpeed);
                }
            }

            allUnits.removeIf(unit -> !unit.isAlive());
        }
    }

    private void printHealthBar(Unit unit) {
        int maxHealth = getMaxHealth(unit);
        int currentHealth = unit.getHealth();

        int barWidth = 20;
        int filledWidth = (int) ((double) currentHealth / maxHealth * barWidth);

        StringBuilder healthBar = new StringBuilder("[");
        for (int i = 0; i < barWidth; i++) {
            if (i < filledWidth) {
                healthBar.append("█");
            } else {
                healthBar.append("░");
            }
        }
        healthBar.append("] ").append(currentHealth).append("/").append(maxHealth);

        System.out.println(unit.getName() + ": " + healthBar.toString());
    }

    private int getMaxHealth(Unit unit) {

        switch (unit.getUnitType()) {
            case "Лучник": return 100;
            case "Мечник": return 150;
            case "Копейщик": return 120;
            case "Всадник": return 200;
            default: return 100;
        }
    }

    private boolean hasAliveUnits(Army army) {
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                return true;
            }
        }
        return false;
    }

    public void setPrintBattleLog(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    public PrintBattleLog getPrintBattleLog() {
        return printBattleLog;
    }

    public void setSimSpeed(int simSpeed) {
        this.simSpeed = simSpeed;
    }

    public int getSimSpeed() {
        return simSpeed;
    }
}