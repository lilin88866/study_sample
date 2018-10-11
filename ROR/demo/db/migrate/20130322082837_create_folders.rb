class CreateFolders < ActiveRecord::Migration
  def change
    create_table :folders do |t|
      t.string :name
      t.text :bio
      t.date :create

      t.timestamps
    end
  end
end
