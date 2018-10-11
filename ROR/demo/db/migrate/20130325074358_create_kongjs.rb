class CreateKongjs < ActiveRecord::Migration
  def change
    create_table :kongjs do |t|
      t.string :name
      t.text :description
      t.boolean :is_public
      t.integer :capacity

      t.timestamps
    end
  end
end
