package cn.nukkit.inventory.transaction.action;

import cn.nukkit.Player;
import cn.nukkit.inventory.transaction.CraftingTransaction;
import cn.nukkit.inventory.transaction.InventoryTransaction;
import cn.nukkit.item.Item;

/**
 * @author CreeperFace
 */
public class CraftingTransferMaterialAction extends InventoryAction {

    public CraftingTransferMaterialAction(Item sourceItem, Item targetItem, int slot) {
        super(sourceItem, targetItem);
    }

    @Override
    public void onAddToTransaction(InventoryTransaction transaction) {
        if (transaction instanceof CraftingTransaction) {
            if (this.sourceItem.isNull()) {
                ((CraftingTransaction) transaction).setInput(this.targetItem);
            } else if (this.targetItem.isNull()) {
                ((CraftingTransaction) transaction).setExtraOutput(this.sourceItem);
            } else {
                // Anarchy build: accept mismatched/NBT-modified items instead of
                // throwing and crashing packet handling.
                int consumed = this.sourceItem.getCount() > this.targetItem.getCount()
                        ? this.sourceItem.getCount() - this.targetItem.getCount()
                        : Math.max(1, this.sourceItem.getCount());
                Item consumedItem = this.sourceItem.clone();
                consumedItem.setCount(consumed);
                this.sourceItem = Item.get(Item.AIR);
                this.targetItem = consumedItem;
                ((CraftingTransaction) transaction).setInput(consumedItem);
            }
        }
        // Anarchy build: silently ignore when added to a non-crafting transaction.
    }

    @Override
    public boolean isValid(Player source) {
        return true;
    }

    @Override
    public boolean execute(Player source) {
        return true;
    }

    @Override
    public void onExecuteSuccess(Player $source) {
    }

    @Override
    public void onExecuteFail(Player source) {
    }
}
