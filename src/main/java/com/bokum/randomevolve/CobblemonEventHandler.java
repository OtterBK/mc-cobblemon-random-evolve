package com.bokum.randomevolve;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.abilities.Abilities;
import com.cobblemon.mod.common.api.abilities.Ability;
import com.cobblemon.mod.common.api.abilities.AbilityTemplate;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CobblemonEventHandler {
    private static final Random random = new Random();

    public static void handleRandomEvolution(Pokemon pokemon) {
        // 1. 야생 포켓몬은 건드리지 않음 (주인이 없으면 패스)
        if (pokemon.getOwnerUUID() == null) return;

        // 2. 이로치(Shiny) 여부 기억해두기
        boolean isShiny = pokemon.getShiny();
        String oldName = pokemon.getSpecies().getName(); // 로그용

        // 3. 구현된 모든 포켓몬 종(Species) 가져오기
        List<Species> implementedSpecies = new ArrayList<>(PokemonSpecies.INSTANCE.getImplemented());

        if (!implementedSpecies.isEmpty()) {
            // 랜덤 뽑기
            Species randomSpecies = implementedSpecies.get(random.nextInt(implementedSpecies.size()));

            // 종 변경 (진화!)
            pokemon.setSpecies(randomSpecies);
        }

        // ---------------------------------------------------------
        // 특성(Ability) 랜덤 변경
        // ---------------------------------------------------------
        List<AbilityTemplate> allAbilities = new ArrayList<>(Abilities.all());

        if (!allAbilities.isEmpty()) {
            AbilityTemplate randomAbilityTemplate = allAbilities.get(random.nextInt(allAbilities.size()));

            // [수정 포인트]
            // new Ability()는 internal이라 사용 불가.
            // 대신 template.create()를 쓰되, Java에서는 인자 2개를 꼭 넣어줘야 함.
            // 인자 1: forced (보통 false)
            // 인자 2: priority (보통 Priority.LOW 또는 NORMAL)
            Ability newAbility = randomAbilityTemplate.create(false, Priority.LOW);

            pokemon.updateAbility(newAbility);
        }
        // ---------------------------------------------------------

        // 4. 이로치 복구
        pokemon.setShiny(isShiny);

        // 5. 개체값(IVs) 0~31 랜덤 리롤
        pokemon.getIvs().set(Stats.HP, random.nextInt(32));
        pokemon.getIvs().set(Stats.ATTACK, random.nextInt(32));
        pokemon.getIvs().set(Stats.DEFENCE, random.nextInt(32));
        pokemon.getIvs().set(Stats.SPECIAL_ATTACK, random.nextInt(32));
        pokemon.getIvs().set(Stats.SPECIAL_DEFENCE, random.nextInt(32));
        pokemon.getIvs().set(Stats.SPEED, random.nextInt(32));

        // 6. 체력 회복 (종족값이 바뀌면 체력이 꼬일 수 있음)
        pokemon.heal();

        // 7. 로그 출력 (게임 내 채팅이 아니라 콘솔에 뜹니다)
        System.out.println("★ 진화 감지! " + oldName + " -> " + pokemon.getSpecies().getName() + " (으)로 변신!");
    }
}