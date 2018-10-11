# require 'rubygems'
# require 'activerecord'

# Rating = struct.new(:name, :ratings)
# rating = Rating.new("rails", [10,9,8,7,6])

# puts rating.to_json
# puts rating.to_yaml

puts [12=>7,1=>8]

#group_by
post = ["lilin","linde"]
groups = post.group_by{|post| post}
puts groups

post.each {
	|temp| 
	puts temp
}
#find

# finds = post.find(:first)
# finds = post.find(:all)

# puts finds
# finds.each{
# 	|temp| 
# 	puts temp
# }

#sum
num = [10,9,8,7,6]
sum = 0
num.each {|temp| puts sum += temp}

#string

string = "my name lilin"



puts Product.find(:all, :conditions=>"price='90'",:select => "title")
