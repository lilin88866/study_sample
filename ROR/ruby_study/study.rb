def self.up
	create_table :products do |t|
		t.string :title
		#.....
	end
	create_table :orders do |t|
		t.string :name
	end
	create_table :line_items do |t|
		t.integer :product_id
		t.integer :order_id
		t.integer :quantity
		t.decimal :unit_price, :precision => 8, :scale => 2
	end

end