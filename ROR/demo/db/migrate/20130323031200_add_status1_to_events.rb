class AddStatus1ToEvents < ActiveRecord::Migration
  def change
    add_column :events, :status, :string
  end
end
