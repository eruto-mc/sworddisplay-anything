package net.erutobusiness.sworddisplayanything.mixin;

import com.sofodev.sworddisplay.blocks.SwordDisplayBlock;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Sword Displays の剣立てに「剣・斧」以外も置けるようにする。
 *
 * <p><b>なぜ mixin か</b>: Sword Displays は自前タグ {@code sworddisplay:swords} も見るので、
 * datapack でタグに足せば個別のアイテムは増やせる（→ datapacks/sword_display_extra）。
 * ただし<b>タグにワイルドカードが無い</b>ため「何でも置ける」は書けない。
 * 部の要望は「クリーバーも本も置きたい＝置くかどうかはプレイヤーの気持ち次第」なので、
 * 判定そのものを外す。
 *
 * <p><b>当て先</b>: {@code SwordDisplayBlock#use}（SRG {@code m_6227_}）の中にある
 * {@code ItemStack.is(TagKey)} 3か所（{@code sworddisplay:swords} / {@code minecraft:swords} /
 * {@code minecraft:axes}）。bytecode で3回だけ呼ばれていることを確認済みで、
 * <b>いずれも「置けるか」の判定にしか使われていない</b>。
 *
 * <p><b>壁掛けとケースも一緒に効く</b>: {@code SwordWallDisplayBlock} と {@code SwordCaseBlock} は
 * どちらも {@code SwordDisplayBlock} を継承していて {@code use} を上書きしていないため、
 * この1本で全78ブロックに効く。
 *
 * <p><b>壊れないと言える根拠</b>: このMODは表示物を {@code SwordDisplayTile} の NBT キー
 * {@code displayed_item} に <b>ただの {@code ItemStack}</b> として持ち、描画も {@code ItemStack} を
 * そのまま描くだけ。{@code SwordItem} へのキャストがどこにも無いことを、ブロック3種・タイル・
 * 描画クラスの逆アセンブルで確認した。したがって任意アイテムでも型で落ちない。
 * ⚠ ただし<b>見え方は保証されない</b>（台座の回転・拡大は薄い剣モデル向け）。
 *
 * <p><b>空手は素通り</b>: 取り出し（スニーク＋空手）の分岐はこの判定より前にあるので影響しない。
 * それでも保険として {@code !stack.isEmpty()} を返す。
 *
 * <p>{@code expect = 3}: 3か所すべてに当たることを期待するが、当たらなくても<b>起動は止めない</b>
 * （{@code require} は既定の1）。Sword Displays が更新されて呼び出し数が変わったら、
 * ログに警告が出るので気づける。
 */
@Mixin(SwordDisplayBlock.class)
public class SwordDisplayBlockMixin {

    // ⚠ 当て先は SRG 名で書く。配布 jar の SwordDisplayBlock は Block#use を上書きしており、
    //   実行時のメソッド名は m_6227_。ここを "use" と書くと refmap に写像が入らず
    //   （AP が「Unable to determine descriptor」と警告する）、実行時に当たらない。
    @Redirect(
            method = "m_6227_(Lnet/minecraft/world/level/block/state/BlockState;"
                    + "Lnet/minecraft/world/level/Level;"
                    + "Lnet/minecraft/core/BlockPos;"
                    + "Lnet/minecraft/world/entity/player/Player;"
                    + "Lnet/minecraft/world/InteractionHand;"
                    + "Lnet/minecraft/world/phys/BlockHitResult;)"
                    + "Lnet/minecraft/world/InteractionResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"
            ),
            expect = 3
    )
    private boolean swordDisplayAnything$acceptAnyItem(ItemStack stack, TagKey<Item> tag) {
        return !stack.isEmpty();
    }
}
